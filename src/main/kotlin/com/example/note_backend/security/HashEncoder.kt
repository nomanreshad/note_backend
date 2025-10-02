package com.example.note_backend.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

private typealias Hash = String

@Component
class HashEncoder {
    
    private val bcrypt = BCryptPasswordEncoder()
    
    fun encode(raw: String): Hash = bcrypt.encode(raw)
    
    fun matches(raw: String, hashed: String) = bcrypt.matches(raw, hashed)
}