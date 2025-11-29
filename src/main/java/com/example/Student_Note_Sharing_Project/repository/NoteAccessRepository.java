package com.example.Student_Note_Sharing_Project.repository;

import com.example.Student_Note_Sharing_Project.model.NoteAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NoteAccessRepository extends JpaRepository<NoteAccess,Long> {
    Optional<NoteAccess> findByNoteIdAndAllowedUsername(Long noteId, String allowedUsername);
}
