package br.com.ls.hunter_market_api.service;

import br.com.ls.hunter_market_api.entity.Usuario;
import br.com.ls.hunter_market_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public Usuario salvarUsuario(Usuario usuario, MultipartFile foto) throws IOException {
        usuario.setDataCadastro(LocalDate.now());

        // Criptografar a senha antes de salvar
        if (usuario.getSenha() != null) {
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        if (foto != null && !foto.isEmpty()) {
            String nomeArquivo = System.currentTimeMillis() + "_" + foto.getOriginalFilename();

            // Caminho absoluto para a pasta de upload dentro do projeto
            Path caminhoAbsoluto = Paths.get(System.getProperty("user.dir"), uploadDir);

            // Garante que o diretório existe, se não cria
            Files.createDirectories(caminhoAbsoluto);

            // Arquivo completo com nome
            Path destino = caminhoAbsoluto.resolve(nomeArquivo);

            System.out.println("Salvando em: " + destino.toAbsolutePath());

            // Salva o arquivo
            foto.transferTo(destino.toFile());

            // Salva o nome do arquivo no usuário (para buscar depois)
            usuario.setFotoPath(nomeArquivo);
        }

        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public boolean verificarSenha(String senhaDigitada, String senhaCriptografada) {
        return passwordEncoder.matches(senhaDigitada, senhaCriptografada);
    }
}
