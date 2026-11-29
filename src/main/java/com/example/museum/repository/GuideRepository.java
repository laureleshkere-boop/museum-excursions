package com.example.museum.repository;

import com.example.museum.model.Guide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface GuideRepository extends JpaRepository<Guide, Long> {

    List<Guide> findAllByOrderByLastNameAscFirstNameAsc();

    /**
     * Гиды, у которых на указанный момент нет другой экскурсии.
     * Экскурсия с id = excludeId не учитывается (нужно при редактировании).
     */
    @Query("""
            select g from Guide g
            where not exists (
                select 1 from Excursion e
                where e.guide = g
                  and e.dateTime = :dateTime
                  and e.id <> :excludeId)
            order by g.lastName, g.firstName
            """)
    List<Guide> findFreeAt(@Param("dateTime") LocalDateTime dateTime,
                           @Param("excludeId") Long excludeId);
}
