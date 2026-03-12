package com.app.serviceimplements;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dto.CirculationResponseDTO;
import com.app.entity.Book;
import com.app.entity.BookCopy;
import com.app.entity.Circulation;
import com.app.entity.User;
import com.app.enums.CirculationAction;
import com.app.enums.CirculationStatus;
import com.app.enums.CopyStatus;
import com.app.repository.BookCopyRepository;
import com.app.repository.CirculationRepository;
import com.app.repository.UserRepository;
import com.app.service.CirculationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CirculationServiceImpl implements CirculationService {

    private final CirculationRepository circulationRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;

    @Override
    public CirculationResponseDTO borrowBook(
            String email,
            UUID bookCopyId,
            OffsetDateTime dueDate
    ) {

        if (dueDate == null) {
            throw new RuntimeException("Due date cannot be null");
        }

        if (dueDate.isBefore(OffsetDateTime.now())) {
            throw new RuntimeException("Due date cannot be in the past");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BookCopy bookCopy = bookCopyRepository.lockBookCopy(bookCopyId)
                .orElseThrow(() -> new RuntimeException("Book copy not found"));

        boolean alreadyIssued =
                circulationRepository
                        .existsByBookCopyIdAndReturnedAtIsNull(bookCopyId);
        
        if (bookCopy.getStatus() != CopyStatus.AVAILABLE)
            throw new RuntimeException("Book copy not available");

        Book book = bookCopy.getBook();

        if (book.getAvailableCopies() <= 0)
            throw new RuntimeException("No copies available");

        bookCopy.setStatus(CopyStatus.BORROWED);

        book.setAvailableCopies(
                book.getAvailableCopies() - 1
        );

        if (alreadyIssued) {
            throw new RuntimeException("Book already issued");
        }

        Circulation circulation = Circulation.builder()
                .user(user)
                .bookCopy(bookCopy)
                .action(CirculationAction.ISSUE)
                .status(CirculationStatus.ACTIVE)
                .issuedAt(OffsetDateTime.now())
                .dueDate(dueDate)
                .fineAmount(BigDecimal.ZERO)
                .build();

        Circulation saved = circulationRepository.save(circulation);

        return mapToDTO(saved);
    }

    @Override
    public Page<CirculationResponseDTO> getAllCirculation(
            String keyword,
            Pageable pageable
    ) {

    	Page<CirculationResponseDTO> page;

    	if (keyword != null && !keyword.isBlank()) {

    	    page = circulationRepository.searchCirculation(keyword, pageable);

    	} else {

    	    Page<Circulation> circulationPage = circulationRepository.findAll(pageable);

    	    page = circulationPage.map(this::mapToDTO);

    	}

    	return page;
    }

    @Override
    public List<CirculationResponseDTO> getMyCirculation(
            String email,
            String keyword
    ) 
    {

        List<Circulation> list;

        if (keyword != null && !keyword.isBlank()) {
            list = circulationRepository.searchMyCirculation(email, keyword);
        } else {
            list = circulationRepository.findByUser_Email(email);
        }

        return list.stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public CirculationResponseDTO returnBook(UUID circulationId, String email) {

        Circulation circulation = circulationRepository.findById(circulationId)
                .orElseThrow(() -> new RuntimeException("Circulation not found"));

        if (!circulation.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You are not allowed to return this book");
        }

        if (circulation.getStatus() == CirculationStatus.RETURNED) {
            throw new RuntimeException("Book already returned");
        }

        OffsetDateTime now = OffsetDateTime.now();

       
        BookCopy bookCopy = circulation.getBookCopy();
        Book book = bookCopy.getBook();

        circulation.setAction(CirculationAction.RETURN);
        circulation.setReturnedAt(now);
        circulation.setStatus(CirculationStatus.RETURNED);

       
        bookCopy.setStatus(CopyStatus.AVAILABLE);

     
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        BigDecimal fineAmount = BigDecimal.ZERO;

        if (circulation.getDueDate() != null &&
                now.isAfter(circulation.getDueDate())) {

            long overdueDays = ChronoUnit.DAYS.between(
                    circulation.getDueDate().toLocalDate(),
                    now.toLocalDate()
            );

            if (overdueDays > 0) {

                Map<String, Object> settings =
                        bookCopy.getLibrary()
                                .getInstitution()
                                .getSettings();

                Integer finePerDay = 0;

                if (settings != null) {
                    Object fineValue = settings.get("finePerDay");
                    if (fineValue instanceof Number) {
                        finePerDay = ((Number) fineValue).intValue();
                    }
                }

                fineAmount = BigDecimal.valueOf(overdueDays)
                        .multiply(BigDecimal.valueOf(finePerDay));
            }
        }

        circulation.setFineAmount(fineAmount);

        Circulation saved = circulationRepository.save(circulation);

        return mapToDTO(saved);
    }

    private CirculationResponseDTO mapToDTO(Circulation circulation) {

        return CirculationResponseDTO.builder()
                .id(circulation.getId())
                .bookTitle(circulation.getBookCopy().getBook().getTitle())
                .accessionNumber(circulation.getBookCopy().getAccessionNumber())
                .libraryName(circulation.getBookCopy().getLibrary().getName())
                .userName(circulation.getUser().getName())
                .status(circulation.getStatus())
                .issuedAt(circulation.getIssuedAt().toLocalDateTime())
                .dueDate(circulation.getDueDate().toLocalDateTime())
                .returnedAt(
                        circulation.getReturnedAt() != null
                                ? circulation.getReturnedAt().toLocalDateTime()
                                : null
                )
                .fineAmount(circulation.getFineAmount())
                .build();
    }
}