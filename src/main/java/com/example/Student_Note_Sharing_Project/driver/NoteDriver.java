package com.example.Student_Note_Sharing_Project.driver;

import com.example.Student_Note_Sharing_Project.model.AccessLevel;
import com.example.Student_Note_Sharing_Project.model.Note;
import com.example.Student_Note_Sharing_Project.model.NoteAccess;
import com.example.Student_Note_Sharing_Project.repository.NoteAccessRepository;
import com.example.Student_Note_Sharing_Project.repository.NoteRepository;
import jakarta.persistence.Access;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/notes")
public class NoteDriver {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteAccessRepository noteAccessRepository;

    //Creating the stuff
    @PostMapping("/create")
    public Note createNote(@RequestBody Note noteRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Note note = new Note();
        note.setTitle(noteRequest.getTitle());
        note.setContent(noteRequest.getContent());
        note.setNotePassword(noteRequest.getNotePassword());
        note.setOwnerUsername(auth.getName());
        note.setLastModified(noteRequest.getLastModified());

        Note SavedNote = noteRepository.save(note);
        noteAccessRepository.save(new NoteAccess(SavedNote.getId(), auth.getName(), AccessLevel.OWNER));
        return SavedNote;
    }

    @PostMapping("/share")
    public ResponseEntity<String> shareNote(@RequestBody ShareRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        var access = noteAccessRepository.findByNoteIdAndAllowedUsername(request.noteId, auth.getName());

        if (access.isEmpty() || access.get().getAccessLevel() != AccessLevel.OWNER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only the Owner can share this note.");
        }
        noteAccessRepository.save(new NoteAccess(request.noteId, request.targetUser, request.level));
        return ResponseEntity.ok("Shared note with " + request.targetUser);
    }

    @PutMapping("/update/{noteId}")
    public ResponseEntity<?> updateNote(@PathVariable Long noteId, @RequestBody String newContent) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        var access = noteAccessRepository.findByNoteIdAndAllowedUsername(noteId, auth.getName());

        if (access.isEmpty() || access.get().getAccessLevel() == AccessLevel.VIEWER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are in View-Only mode.");
        }

        Note note = noteRepository.findById(noteId).orElseThrow();
        note.setContent(newContent);
        note.setLastModified(LocalDateTime.now());
        noteRepository.save(note);
        return ResponseEntity.ok("Note Updated");
    }

    @GetMapping("/read/{noteId}")
    public ResponseEntity<?> readNote(@PathVariable Long noteId, @RequestParam(required = false) String pass) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (noteAccessRepository.findByNoteIdAndAllowedUsername(noteId, auth.getName()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied");
        }

        Note note = noteRepository.findById(noteId).orElseThrow();
        if (note.getNotePassword() != null && !note.getNotePassword().isEmpty()) {
            if (pass == null || !pass.equals(note.getNotePassword())) {
                return ResponseEntity.status(HttpStatus.LOCKED).body("Password Required");
            }
        }
        return ResponseEntity.ok(note);
    }

    @Data
    static class ShareRequest {
        public Long noteId;
        public String targetUser;
        public AccessLevel level;
    }
}
