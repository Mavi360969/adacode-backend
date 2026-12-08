package com.adacode.controller;

import com.adacode.model.Usuaria;
import com.adacode.repository.UsuariaRepository;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarias")
public class UsuariaController {

    @Autowired
    private UsuariaRepository usuariaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${adacode.admin-email:}")
    private String adminEmail;

    @Value("${adacode.admin-password:}")
    private String adminPassword;

    @Value("${adacode.demo-password:}")
    private String demoPassword;

    // Cria o administrador somente quando as variáveis de ambiente forem informadas.
    @PostConstruct
    public void criarAdminPadrao() {
        String antigo = "admin@adacode.com";
        usuariaRepository.findByEmailIgnoreCase(antigo).ifPresent(antigoAdmin -> {
            if (!antigoAdmin.getEmail().equalsIgnoreCase(adminEmail)) {
                usuariaRepository.delete(antigoAdmin);
            }
        });

        if (adminEmail == null || adminEmail.isBlank() ||
            adminPassword == null || adminPassword.length() < 8) {
            return;
        }

        String email = adminEmail.trim().toLowerCase();
        Usuaria admin = usuariaRepository.findByEmailIgnoreCase(email).orElseGet(Usuaria::new);
        if (admin.getNomeCompleto() == null || admin.getNomeCompleto().isBlank()) {
            admin.setNomeCompleto("Administradora AdaCode");
        }
        admin.setEmail(email);
        admin.setSenha(passwordEncoder.encode(adminPassword));
        admin.setPapel("ADMIN");
        admin.setMomentoCarreira(
            admin.getMomentoCarreira() == null
                ? "Liderança & Gestão da Comunidade"
                : admin.getMomentoCarreira()
        );
        admin.setLinkedinUrl(admin.getLinkedinUrl() == null ? "" : admin.getLinkedinUrl());
        admin.setTituloProfissional(
            admin.getTituloProfissional() == null
                ? "Fundadora & Administradora AdaCode"
                : admin.getTituloProfissional()
        );
        admin.setArea(
            admin.getArea() == null ? "Análise e Desenvolvimento de Sistemas" : admin.getArea()
        );
        admin.setSenioridade(admin.getSenioridade() == null ? "Liderança" : admin.getSenioridade());
        admin.setCidade(admin.getCidade() == null ? "São Paulo, SP" : admin.getCidade());
        admin.setBio(admin.getBio() == null ? "Administradora da plataforma AdaCode." : admin.getBio());
        admin.setDisponivelMentoria(
            admin.getDisponivelMentoria() == null ? true : admin.getDisponivelMentoria()
        );
        usuariaRepository.save(admin);
    }

    @PostConstruct
    public void criarContasDemonstracao() {
        if (demoPassword == null || demoPassword.isBlank()) {
            return;
        }

        criarContaDemo(
            "camila@adacode.com",
            "Camila Ferreira",
            "Estudando programação / Curso",
            "Estudante de Desenvolvimento Full Stack",
            "Desenvolvimento",
            "São Paulo, SP",
            "Migrando da área administrativa para tecnologia.",
            "Java, Spring Boot, ReactJS, MySQL"
        );
        criarContaDemo(
            "mariana@adacode.com",
            "Mariana Souza",
            "Em transição de carreira",
            "Analista de Dados em formação",
            "Dados",
            "Curitiba, PR",
            "Trazendo didática e análise crítica da sala de aula para dados.",
            "Python, SQL, Power BI"
        );
        criarContaDemo(
            "juliana@adacode.com",
            "Juliana Prado",
            "Atuando na área tech",
            "Engenheira de Software Sênior",
            "Desenvolvimento",
            "Belo Horizonte, MG",
            "Ajudo pessoas a vencer o medo de entrevistas técnicas.",
            "Arquitetura, APIs, Cloud"
        );
        criarContaDemo(
            "renata.demo@adacode.com",
            "Renata Okafor",
            "Liderança na área tech",
            "Gerente de Engenharia",
            "Liderança",
            "São Paulo, SP",
            "Defendo processos seletivos transparentes.",
            "Gestão Técnica, Carreira, Liderança"
        );
    }

    private void criarContaDemo(String email, String nome, String momento, String titulo,
                                String area, String cidade, String bio, String habilidades) {
        if (usuariaRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        Usuaria usuaria = new Usuaria();
        usuaria.setNomeCompleto(nome);
        usuaria.setEmail(email);
        usuaria.setSenha(passwordEncoder.encode(demoPassword));
        usuaria.setPapel("MEMBRA");
        usuaria.setMomentoCarreira(momento);
        usuaria.setTituloProfissional(titulo);
        usuaria.setArea(area);
        usuaria.setSenioridade("Júnior");
        usuaria.setCidade(cidade);
        usuaria.setBio(bio);
        usuaria.setFormacao("Formação AdaCode");
        usuaria.setHabilidades(habilidades);
        usuaria.setLinkedinUrl("");
        usuaria.setGithubUrl("");
        usuaria.setDisponivelMentoria(false);
        usuariaRepository.save(usuaria);
    }

    @GetMapping
    public List<Usuaria> listarTodas() {
        List<Usuaria> lista = usuariaRepository.findAll();
        lista.forEach(u -> u.setSenha(""));
        return lista;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Usuaria novaUsuaria,
                                       HttpServletRequest request) {
        if (novaUsuaria.getEmail() == null || novaUsuaria.getSenha() == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "E-mail e senha são obrigatórios."));
        }

        String email = novaUsuaria.getEmail().trim().toLowerCase();
        if (email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Informe um e-mail válido."));
        }
        if (!senhaForte(novaUsuaria.getSenha())) {
            return ResponseEntity.badRequest().body(Map.of(
                "erro",
                "A senha deve ter pelo menos 8 caracteres, maiúscula, minúscula, número e símbolo."
            ));
        }

        if (usuariaRepository.findByEmailIgnoreCase(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Este e-mail já está cadastrado. Tente entrar na sua conta."));
        }

        novaUsuaria.setEmail(email);
        novaUsuaria.setPapel("MEMBRA");
        novaUsuaria.setSenha(passwordEncoder.encode(novaUsuaria.getSenha()));
        if (novaUsuaria.getNomeCompleto() == null || novaUsuaria.getNomeCompleto().isBlank()) {
            String apelido = email.substring(0, email.indexOf('@'));
            novaUsuaria.setNomeCompleto(
                apelido.isEmpty()
                    ? "Membra"
                    : apelido.substring(0, 1).toUpperCase() + apelido.substring(1)
            );
        }
        if (novaUsuaria.getMomentoCarreira() == null) {
            novaUsuaria.setMomentoCarreira("Estudando programação / Curso");
        }
        if (novaUsuaria.getTituloProfissional() == null) {
            novaUsuaria.setTituloProfissional("");
        }
        if (novaUsuaria.getArea() == null) {
            novaUsuaria.setArea("Análise e Desenvolvimento de Sistemas");
        }
        if (novaUsuaria.getSenioridade() == null) {
            novaUsuaria.setSenioridade("Estágio / Transição");
        }
        if (novaUsuaria.getCidade() == null) {
            novaUsuaria.setCidade("");
        }
        if (novaUsuaria.getLinkedinUrl() == null) {
            novaUsuaria.setLinkedinUrl("");
        }
        if (novaUsuaria.getGithubUrl() == null) {
            novaUsuaria.setGithubUrl("");
        }
        if (novaUsuaria.getDisponivelMentoria() == null) {
            novaUsuaria.setDisponivelMentoria(false);
        }

        Usuaria salva = usuariaRepository.save(novaUsuaria);
        salva.setSenha("");
        criarContextoAutenticado(salva, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciais,
                                   HttpServletRequest request) {
        String email = credenciais.get("email");
        String senha = credenciais.get("senha");

        if (email == null || senha == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("erro", "E-mail e senha são obrigatórios."));
        }

        var encontrada = usuariaRepository.findByEmailIgnoreCase(email.trim());

        if (encontrada.isEmpty() || !passwordEncoder.matches(senha, encontrada.get().getSenha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha inválidos."));
        }

        Usuaria usuaria = encontrada.get();
        usuaria.setSenha("");
        criarContextoAutenticado(usuaria, request);
        return ResponseEntity.ok(usuaria);
    }

    @GetMapping("/me")
    public ResponseEntity<?> usuarioAtual(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Object usuarioId = session.getAttribute("USUARIO_ID");
        if (!(usuarioId instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return usuariaRepository.findById((Long) usuarioId).map(usuaria -> {
            usuaria.setSenha("");
            return ResponseEntity.ok(usuaria);
        }).orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarPerfil(@PathVariable Long id,
                                             @RequestBody Usuaria dados,
                                             HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Object usuarioId = session.getAttribute("USUARIO_ID");
        Object papel = session.getAttribute("USUARIO_PAPEL");
        boolean podeEditar = usuarioId instanceof Long && ((Long) usuarioId).equals(id)
            || "ADMIN".equals(papel);
        if (!podeEditar) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return usuariaRepository.findById(id).map(u -> {
            u.setNomeCompleto(dados.getNomeCompleto());
            u.setMomentoCarreira(dados.getMomentoCarreira());
            u.setTituloProfissional(dados.getTituloProfissional());
            u.setArea(dados.getArea());
            u.setSenioridade(dados.getSenioridade());
            u.setCidade(dados.getCidade());
            u.setBio(dados.getBio());
            u.setExperiencia(dados.getExperiencia());
            u.setFormacao(dados.getFormacao());
            u.setHabilidades(dados.getHabilidades());
            u.setFotoPerfil(dados.getFotoPerfil());
            u.setFotoCapa(dados.getFotoCapa());
            u.setLinkedinUrl(dados.getLinkedinUrl());
            u.setGithubUrl(dados.getGithubUrl());
            u.setDisponivelMentoria(dados.getDisponivelMentoria());
            Usuaria atualizada = usuariaRepository.save(u);
            atualizada.setSenha("");
            return ResponseEntity.ok(atualizada);
        }).orElse(ResponseEntity.notFound().build());
    }

    private boolean senhaForte(String senha) {
        return senha != null &&
            senha.length() >= 8 &&
            senha.matches(".*[A-Z].*") &&
            senha.matches(".*[a-z].*") &&
            senha.matches(".*[0-9].*") &&
            senha.matches(".*[^A-Za-z0-9].*");
    }

    private void criarContextoAutenticado(Usuaria usuaria, HttpServletRequest request) {
        String papel = usuaria.getPapel() == null ? "MEMBRA" : usuaria.getPapel();
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + papel));
        var authentication =
            new UsernamePasswordAuthenticationToken(usuaria.getEmail(), null, authorities);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        session.setAttribute("USUARIO_ID", usuaria.getId());
        session.setAttribute("USUARIO_PAPEL", papel);
    }
}