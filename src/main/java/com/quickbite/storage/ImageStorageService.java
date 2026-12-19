
package com.quickbite.storage;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {

    String store(MultipartFile image);

    void delete(String imageUrl);
}
