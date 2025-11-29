package com.example.Student_Note_Sharing_Project.repository;

import com.example.Student_Note_Sharing_Project.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note,Long> {
}
