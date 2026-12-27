package br.dev.pedidos.service;

import br.dev.pedidos.domain.User;
import br.dev.pedidos.dto.Views.*;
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

    public List<UserView> list() {
        return repository.findAll().stream().map(UserView::new).toList();
    }

    private User find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFound(id));
    }

    public UserView get(Long id) {
        return new UserView(find(id));
    }

    @Transactional
    public UserView create(CreateUserInput input) {
        User user = new User();
        user.setPassword(encoder.encode(input.password()));
        return save(user, input.contact());
    }

    @Transactional
    public UserView update(Long id, UserInput input) {
        return save(find(id), input);
    }

    private UserView save(User user, UserInput input) {
        user.setName(input.name().strip());
        user.setEmail(input.email().toLowerCase(java.util.Locale.ROOT));
        user.setPhone(input.phone().strip());
        return new UserView(repository.saveAndFlush(user));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
        repository.flush();
    }
}
