
package com.quickbite.menu;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.quickbite.storage.ImageStorageService;

@Service
public class MenuItemService {

    private static final Logger logger =
            LoggerFactory.getLogger(MenuItemService.class);

    private final MenuItemRepository menuItemRepository;
    private final ImageStorageService imageStorageService;

    public MenuItemService(
            MenuItemRepository menuItemRepository,
            ImageStorageService imageStorageService) {

        this.menuItemRepository = menuItemRepository;
        this.imageStorageService = imageStorageService;
    }

    // Create MenuItem
    @Transactional
    public MenuItem createMenuItem(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    // View MenuItem
    @Transactional(readOnly = true)
    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    // Get available menu items
    @Transactional(readOnly = true)
    public List<MenuItem> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue();
    }

    // Get menu item by ID
    @Transactional(readOnly = true)
    public MenuItem getMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Menu item not found with ID: " + id));
    }

    // Upload or replace menu item image
    @Transactional
    public MenuItem uploadMenuItemImage(Long id, MultipartFile image) {

        MenuItem existingMenuItem = getMenuItemById(id);

        String oldImageUrl = existingMenuItem.getImageUrl();

        // Store the new image first
        String newImageUrl = imageStorageService.store(image);

        // Update the menu item's image URL
        existingMenuItem.setImageUrl(newImageUrl);

        // Register file cleanup based on transaction outcome
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        // Database update succeeded. Now remove old image.
                        deleteImageSafely(oldImageUrl);
                    }

                    @Override
                    public void afterCompletion(int status) {
                        // Database transaction failed. Remove new image.
                        if (status != STATUS_COMMITTED) {
                            deleteImageSafely(newImageUrl);
                        }
                    }
                }
        );

        return menuItemRepository.save(existingMenuItem);
    }

    // Delete menu item
    @Transactional
    public void deleteMenuItem(Long id) {

        MenuItem menuItem = getMenuItemById(id);

        String imageUrl = menuItem.getImageUrl();

        // Delete the image only after the database transaction commits
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        deleteImageSafely(imageUrl);
                    }
                }
        );

        menuItemRepository.delete(menuItem);
    }

    // Update menu item
    @Transactional
    public MenuItem updateMenuItem(Long id, MenuItem updatedMenuItem) {

        MenuItem existingMenuItem = getMenuItemById(id);

        existingMenuItem.setName(updatedMenuItem.getName());
        existingMenuItem.setCategory(updatedMenuItem.getCategory());
        existingMenuItem.setPrice(updatedMenuItem.getPrice());
        existingMenuItem.setAvailable(updatedMenuItem.isAvailable());

        return menuItemRepository.save(existingMenuItem);
    }

    // Safely delete an image without interrupting database operations
    private void deleteImageSafely(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        try {
            imageStorageService.delete(imageUrl);
        } catch (RuntimeException exception) {
            logger.warn("Could not delete menu image: {}", imageUrl, exception);
        }
    }
}
