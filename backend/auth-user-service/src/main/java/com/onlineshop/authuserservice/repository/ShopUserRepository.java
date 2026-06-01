package com.onlineshop.authuserservice.repository;

import com.onlineshop.authuserservice.model.ShopUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopUserRepository extends JpaRepository<ShopUser, Long> {

    Optional<ShopUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}