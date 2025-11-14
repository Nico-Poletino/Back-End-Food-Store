package com.example.foodstore.service;

import com.example.foodstore.entity.Rol;
import com.example.foodstore.entity.Usuario;
import com.example.foodstore.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // registra usuario con rol por defecto
    @Transactional
    public Usuario register(Usuario user) {
        String mail = user.getMail();
        String plain = user.getContrasena();
        String nombre = user.getNombre();

        if (mail == null || mail.isBlank() || plain == null || plain.isBlank() || nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "datos invalidos");
        }
        if (usuarioRepository.existsByMail(mail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "email ya registrado");
        }

        user.setContrasena(Sha256Util.hash(plain));
        if (user.getRol() == null) user.setRol(Rol.USUARIO);
        return usuarioRepository.save(user);
    }

    // valida mail y clave
    @Transactional(readOnly = true)
    public Optional<Usuario> authenticate(String mail, String plainPassword) {
        String hashed = Sha256Util.hash(plainPassword);
        return usuarioRepository.findByMail(mail)
                .filter(u -> u.getContrasena().equals(hashed));
    }
}

