package ebankingbackend.demo.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1. Récupère l'en-tête HTTP "Authorization" sur la requête entrante
        String authHeader = request.getHeader("Authorization");

        // 2. S'il n'y a pas d'en-tête ou s'il ne commence pas par "Bearer ",
        // on ne peut pas extraire de JWT : on laisse passer la requête vers les filtres suivants.
        // (Si la route est protégée, Spring renverra plus loin un 401 Unauthorized.)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Retire le préfixe "Bearer " (7 caractères) pour isoler le jeton JWT brut
        String token = authHeader.substring(7);

        try {
            // 4. Vérifie qu'aucune authentification n'a déjà été posée dans le contexte
            // pour cette requête (sécurité / garde-fou d'exécution unique)
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Valide la signature et l'expiration du JWT, puis extrait le "subject" (username)
                String username = jwtService.extractUsername(token);

                // 6. Extrait la liste des rôles du JWT et convertit chaque chaîne
                // (ex. "ROLE_CLIENT") en objet SimpleGrantedAuthority attendu par Spring Security
                List<SimpleGrantedAuthority> authorities = jwtService.extractRoles(token).stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                // 7. Construit l'objet Authentication interne à Spring Security :
                // - 1er param : identité de l'utilisateur (username)
                // - 2e param : mot de passe / credentials (null car déjà authentifié par le JWT)
                // - 3e param : rôles / autorités pour les vérifications hasRole() et @PreAuthorize()
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                // 8. Enregistre l'authentification dans le SecurityContextHolder de la requête courante
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException ex) {
            // 9. Si le JWT est expiré, mal formé ou falsifié : on efface tout contexte éventuel
            // afin que l'utilisateur ne soit pas considéré comme authentifié.
            SecurityContextHolder.clearContext();
        }

        // 10. Passe la main au filtre suivant de la chaîne (puis au DispatcherServlet et au contrôleur).
        // C'est plus loin dans la chaîne que Spring vérifiera les droits (401 si non authentifié, 403 si rôle insuffisant).
        filterChain.doFilter(request, response);
    }
}