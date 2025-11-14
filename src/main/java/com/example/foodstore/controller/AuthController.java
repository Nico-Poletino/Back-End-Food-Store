package com.example.foodstore.controller;

import com.example.foodstore.entity.Usuario;
import com.example.foodstore.service.AuthService;
import com.example.foodstore.dto.UserDTO;
import com.example.foodstore.mapper.MapperUtil;
import com.example.foodstore.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthService authService, UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@RequestBody Map<String, Object> body) {
        // Acepta {name, email, password} o entidad Usuario
        Usuario u = new Usuario();
        if (body.containsKey("email") || body.containsKey("name") || body.containsKey("password")) {
            String name = (String) body.getOrDefault("name", "");
            String email = (String) body.getOrDefault("email", "");
            String password = (String) body.getOrDefault("password", "");
            u.setNombre(name);
            u.setMail(email);
            u.setContrasena(password);
        }
        Usuario saved = authService.register(u);
        return ResponseEntity.status(201).body(MapperUtil.toUserDTO(saved));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        String mail = req.getOrDefault("email", req.get("mail"));
        String password = req.get("password");
        return authService.authenticate(mail, password)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(MapperUtil.toUserDTO(u)))
                .orElseGet(() -> ResponseEntity.status(401).body("credenciales invalidas"));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                     @RequestParam(value = "mail", required = false) String mail) {
        Optional<Usuario> opt;
        if (userId != null) {
            opt = usuarioRepository.findById(userId);
        } else if (mail != null) {
            opt = usuarioRepository.findByMail(mail);
        } else {
            return ResponseEntity.badRequest().body("missing identifier");
        }
        return opt.map(u -> ResponseEntity.ok(MapperUtil.toUserDTO(u)))
                .orElse(ResponseEntity.notFound().build());
    }
}

