package com.example.santanderfoods.santanderfoods.Security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordService {

  private final PasswordEncoder passwordEncoder;

  public String encriptar(String password){
      return passwordEncoder.encode(password);
  }

  public boolean verificar(String password, String passwordEncriptado){
      return passwordEncoder.matches(password, passwordEncriptado);
  }

}
