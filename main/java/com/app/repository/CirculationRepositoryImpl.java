package com.app.repository;

import static com.app.jooq.tables.tables.BookCopies.BOOK_COPIES;
import static com.app.jooq.tables.tables.Books.BOOKS;
import static com.app.jooq.tables.tables.Circulations.CIRCULATIONS;
import static com.app.jooq.tables.tables.Users.USERS;

import java.util.List;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.app.dto.CirculationResponseDTO;

@Repository
public class CirculationRepositoryImpl implements CirculationRepositoryCustom {

    private final DSLContext dsl;

    public CirculationRepositoryImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Page<CirculationResponseDTO> searchCirculation(String keyword, Pageable pageable) {

        Condition condition = DSL.trueCondition();

        if (keyword != null && !keyword.isBlank()) {
            String kw = "%" + keyword.toLowerCase() + "%";

            condition = BOOKS.TITLE.lower().like(kw)
                    .or(USERS.NAME.lower().like(kw));
        }

        var baseQuery = dsl.select(
                CIRCULATIONS.ID,
                BOOKS.TITLE.as("bookTitle"),
                USERS.NAME.as("userName"),
                BOOK_COPIES.ACCESSION_NUMBER.as("accessionNumber"),
                CIRCULATIONS.ISSUED_AT.as("issuedAt"),
                CIRCULATIONS.DUE_DATE.as("dueDate"),
                CIRCULATIONS.RETURNED_AT.as("returnedAt"),
                CIRCULATIONS.FINE_AMOUNT.as("fineAmount")
        )
        .from(CIRCULATIONS)
        .join(BOOK_COPIES).on(CIRCULATIONS.BOOK_COPY_ID.eq(BOOK_COPIES.ID))
        .join(BOOKS).on(BOOK_COPIES.BOOK_ID.eq(BOOKS.ID))
        .join(USERS).on(CIRCULATIONS.USER_ID.eq(USERS.ID))
        .where(condition);

        int total = dsl.fetchCount(baseQuery);

        List<CirculationResponseDTO> result = baseQuery
                .limit(pageable.getPageSize())
                .offset((int) pageable.getOffset())
                .fetchInto(CirculationResponseDTO.class);

        return new PageImpl<>(result, pageable, total);
    }
}