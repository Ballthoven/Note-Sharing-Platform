package com.example.Student_Note_Sharing_Project.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "note_access")
public class NoteAccess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long noteId;

    private String allowedUsername;

    @Enumerated(EnumType.STRING)
    private AccessLevel accessLevel;


    public NoteAccess(Long noteId, String allowedUser, AccessLevel accessLevel) {
        this.noteId = noteId;
        this.allowedUsername = allowedUser;
        this.accessLevel = accessLevel;
    }
}
