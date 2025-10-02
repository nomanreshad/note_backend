package com.example.note_backend.controllers

import com.example.note_backend.controllers.NoteController.NoteResponse
import com.example.note_backend.database.model.Note
import com.example.note_backend.database.repository.NoteRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.bson.types.ObjectId
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

// POST http://localhost:8080/notes
// GET http://localhost:8080/notes?ownerId=123
// DELETE http://localhost:8080/notes/123

@RestController
@RequestMapping("/notes")
class NoteController(
    private val repository: NoteRepository
) {
    
    data class NoteRequest(
        val id: String?,
        @field:NotBlank(message = "Title can't be blank.")
        val title: String,
        @field:NotBlank(message = "Content can't be blank.")
        val content: String,
        val color: Long
    )
    
    data class NoteResponse(
        val id: String,
        val title: String,
        val content: String,
        val color: Long,
        val createdAt: Instant
    )
    
    @PostMapping
    fun save(
        @Valid @RequestBody body: NoteRequest
    ): NoteResponse {
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        val note = repository.save(
            Note(
                title = body.title,
                content = body.content,
                color = body.color,
                createdAt = Instant.now(),
                ownerId = ObjectId(ownerId),
                id = body.id?.let { ObjectId(it) } ?: ObjectId.get()
            )
        )
        
        return note.toNoteResponse()
    }
    
//    @GetMapping
//    fun findByOwnerId(
//        @RequestParam(required = true) ownerId: String
//    ): List<NoteResponse> {
//        return repository.findByOwnerId(ObjectId(ownerId)).map { note ->
//            note.toNoteResponse()
//        }
//    }
    
    @GetMapping
    fun findByOwnerId(): List<NoteResponse> {
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        return repository.findByOwnerId(ObjectId(ownerId)).map { note ->
            note.toNoteResponse()
        }
    }
    
    @DeleteMapping(path = ["/{id}"])
    fun deleteById(@PathVariable id: String) {
        val note = repository.findById(ObjectId(id)).orElseThrow { 
            IllegalArgumentException("Note not found.")
        }
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        
        if (note.ownerId.toHexString() == ownerId) {
            repository.deleteById(ObjectId(id))
        }
    }
}

private fun Note.toNoteResponse(): NoteResponse {
    return NoteResponse(
        id = id.toHexString(),
        title = title,
        content = content,
        color = color,
        createdAt = createdAt
    )
}