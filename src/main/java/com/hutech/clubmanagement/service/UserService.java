package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.PasswordChangeForm;
import com.hutech.clubmanagement.dto.ProfileUpdateForm;
import com.hutech.clubmanagement.dto.RegisterForm;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.Role;
import com.hutech.clubmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerStudent(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase();
        String studentCode = form.getStudentCode().trim().toUpperCase();

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu xác nhận không khớp.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email đã được sử dụng bởi tài khoản khác.");
        }
        if (userRepository.existsByStudentCodeIgnoreCase(studentCode)) {
            throw new BusinessException("Mã số sinh viên đã tồn tại trong hệ thống.");
        }

        User user = new User();
        user.setStudentCode(studentCode);
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setPhone(form.getPhone() != null ? form.getPhone().trim() : null);
        user.setFaculty(form.getFaculty() != null ? form.getFaculty().trim() : null);
        user.setClassName(form.getClassName() != null ? form.getClassName().trim().toUpperCase() : null);
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản."));
    }

    @Transactional(readOnly = true)
    public List<User> findAllSorted() {
        return userRepository.findAllByOrderByFullNameAsc();
    }

    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Role role, Pageable pageable) {
        return userRepository.searchUsers(keyword, role, pageable);
    }

    public User updateProfile(Long userId, ProfileUpdateForm form) {
        User user = getById(userId);
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone() != null ? form.getPhone().trim() : null);
        user.setFaculty(form.getFaculty() != null ? form.getFaculty().trim() : null);
        user.setClassName(form.getClassName() != null ? form.getClassName().trim().toUpperCase() : null);
        return userRepository.save(user);
    }

    public void changePassword(Long userId, PasswordChangeForm form) {
        User user = getById(userId);
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Mật khẩu hiện tại không chính xác.");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu xác nhận không khớp.");
        }
        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
    }

    public User updateUserRoleAndStatus(Long userId, Role role, boolean enabled) {
        User user = getById(userId);
        user.setRole(role);
        user.setEnabled(enabled);
        return userRepository.save(user);
    }
}
