package GeoGasto.domain.service;

import GeoGasto.domain.exception.ResourceNotFoundException;
import GeoGasto.persistence.entity.User;
import GeoGasto.persistence.repository.BudgetRepository;
import GeoGasto.persistence.repository.CategoryRepository;
import GeoGasto.persistence.repository.ExpenseRepository;
import GeoGasto.persistence.repository.GeneralBudgetRepository;
import GeoGasto.persistence.repository.IncomeRepository;
import GeoGasto.persistence.repository.LocationRepository;
import GeoGasto.persistence.repository.NotificationRepository;
import GeoGasto.persistence.repository.RecurringExpenseRepository;
import GeoGasto.persistence.repository.SavedPlaceRepository;
import GeoGasto.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReceiptService receiptService;
    private final NotificationRepository notificationRepository;
    private final GeneralBudgetRepository generalBudgetRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringExpenseRepository recurringExpenseRepository;
    private final IncomeRepository incomeRepository;
    private final SavedPlaceRepository savedPlaceRepository;
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final LocationRepository locationRepository;

    @Transactional
    public void eliminar(String email, String currentPassword) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("La contraseña no es correcta");
        }

        Long userId = user.getId();

        receiptService.eliminarTodosDeUsuario(userId);
        notificationRepository.deleteByUserId(userId);
        generalBudgetRepository.deleteByUserId(userId);
        budgetRepository.deleteByUserId(userId);
        recurringExpenseRepository.deleteByUserId(userId);
        incomeRepository.deleteByUserId(userId);
        savedPlaceRepository.deleteByUserId(userId);
        expenseRepository.deleteByUserId(userId);
        categoryRepository.deleteByUserId(userId);
        locationRepository.deleteByUserId(userId);
        userRepository.delete(user);
    }
}
