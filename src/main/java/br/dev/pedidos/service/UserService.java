package br.dev.pedidos.service;

import br.dev.pedidos.domain.User;
import br.dev.pedidos.dto.request.UserCreateRequestDTO;
import br.dev.pedidos.dto.request.UserUpdateRequestDTO;
import br.dev.pedidos.dto.response.UserResponseDTO;
import br.dev.pedidos.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public List<UserResponseDTO> list() {
        return repository.findAll().stream().map(UserResponseDTO::new).toList();
    }

    private User find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFound(id));
    }

    public UserResponseDTO get(Long id) {
        return new UserResponseDTO(find(id));
    }

    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO input) {
        User user = new User();
        user.setPassword(encoder.encode(input.password()));
        return save(user, input.contact());
    }

    @Transactional
    public UserResponseDTO update(Long id, UserUpdateRequestDTO input) {
        return save(find(id), input);
    }

    private UserResponseDTO save(User user, UserUpdateRequestDTO input) {
        user.setName(input.name().strip());
        user.setEmail(input.email().toLowerCase(java.util.Locale.ROOT));
        user.setPhone(input.phone().strip());
        return new UserResponseDTO(repository.saveAndFlush(user));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
        repository.flush();
    }
}
