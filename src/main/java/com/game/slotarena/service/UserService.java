package com.game.slotarena.service;

import com.game.slotarena.dto.RegisterRequest;
import com.game.slotarena.dto.UserResponse;
import com.game.slotarena.entity.User;
import com.game.slotarena.entity.Wallet;
import com.game.slotarena.repository.UserRepository;
import com.game.slotarena.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final BigDecimal STARTING_BALANCE = BigDecimal.valueOf(1000.00);
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    @Transactional
    public UserResponse register(RegisterRequest request){
        if(userRepository.findByUsername(request.getUsername()).isPresent()){
            throw new IllegalArgumentException("Username already exists");
        }
        User user = mapToUser(request);
        User saved = userRepository.save(user);

        Wallet wallet = createWallet(saved);
        walletRepository.save(wallet);

        return mapToUserResponse(saved, wallet);
    }

    private UserResponse mapToUserResponse(User saved, Wallet wallet) {
        return new UserResponse(saved.getId(), saved.getUsername(), wallet.getBalance());
    }

    private Wallet createWallet(User saved) {
        Wallet wallet = new Wallet();
        wallet.setUser(saved);
        wallet.setBalance(STARTING_BALANCE);
        return wallet;
    }

    private User mapToUser(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setCreatedAtTime(LocalDateTime.now());
        return user;
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found for user id: " + userId));
        return wallet.getBalance();
    }
}
