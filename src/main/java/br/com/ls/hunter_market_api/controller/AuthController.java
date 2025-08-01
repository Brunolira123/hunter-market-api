package br.com.ls.hunter_market_api.controller;

import br.com.ls.hunter_market_api.DTO.LoginRequest;
import br.com.ls.hunter_market_api.DTO.TokenResponse;
import br.com.ls.hunter_market_api.DTO.UsuarioDTO;
import br.com.ls.hunter_market_api.entity.Usuario;
import br.com.ls.hunter_market_api.security.JwtUtil;
import br.com.ls.hunter_market_api.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrarUsuario(
            @RequestPart("usuario") String usuarioJson,
            @RequestPart(value = "foto", required = false) MultipartFile foto
    ) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Usuario usuario = objectMapper.readValue(usuarioJson, Usuario.class);

            Usuario salvo = usuarioService.salvarUsuario(usuario, foto);

            UsuarioDTO dto = new UsuarioDTO(
                    salvo.getId(),
                    salvo.getNome(),
                    salvo.getEmail(),
                    salvo.getFotoPath()
            );

            return ResponseEntity.ok(dto);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao salvar usuário: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginDTO) {
        Usuario usuario = usuarioService.buscarPorEmail(loginDTO.getEmail());

        if (usuario == null || !usuarioService.verificarSenha(loginDTO.getSenha(), usuario.getSenha())) {
            return ResponseEntity.status(401).body("Email ou senha inválidos");
        }

        String token = jwtUtil.gerarToken(usuario.getEmail());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
