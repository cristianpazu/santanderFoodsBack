package com.example.santanderfoods.santanderfoods.Autenticacion.controller;

import com.example.santanderfoods.santanderfoods.Autenticacion.Service.AuthService;
import com.example.santanderfoods.santanderfoods.Autenticacion.entidades.LoginRequest;
import com.example.santanderfoods.santanderfoods.Autenticacion.entidades.LoginResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/autenticacion")
public class AutenticacionController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        authService.logout();
        return ResponseEntity.ok(Map.of("mensaje", "Sesión cerrada correctamente"));
    }

}
