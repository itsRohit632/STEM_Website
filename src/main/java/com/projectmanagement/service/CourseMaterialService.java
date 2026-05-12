package com.projectmanagement.service;

import com.projectmanagement.model.CourseMaterial;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CourseMaterialService {
    /**
     * Save the uploaded file under the given courseName+title.
     * @return a success message.
     */
    String uploadMaterial(String courseName, String title, MultipartFile file)
        throws IOException;

    /**
     * List all materials for the course that the given user (email) is enrolled in.
     */
    List<CourseMaterial> getMaterialsForUser(String email);

    /**
     * Load a single CourseMaterial by its database ID, or throw 404.
     */
    CourseMaterial getMaterial(Long id);
}
