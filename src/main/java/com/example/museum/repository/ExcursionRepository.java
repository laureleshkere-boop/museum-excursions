package com.example.museum.repository;

import com.example.museum.model.Excursion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExcursionRepository extends JpaRepository<Excursion, Long> {

    /**
     * Список экскурсий с фильтрами. JOIN FETCH подгружает выставку и гида одним запросом
     * (иначе при выводе списка было бы по два дополнительных запроса на каждую строку — проблема N+1).
     * Необязательные фильтры: если параметр null — условие не применяется.
     */
    @Query("""
            select e from Excursion e
              join fetch e.exhibition ex
              join fetch e.guide g
            where (:exhibitionId is null or ex.id = :exhibitionId)
              and (:guideId is null or g.id = :guideId)
              and e.dateTime >= :from
              and e.dateTime < :to
            order by e.dateTime
            """)
    List<Excursion> search(@Param("exhibitionId") Long exhibitionId,
                           @Param("guideId") Long guideId,
                           @Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to);

    @Query("""
            select e from Excursion e
              join fetch e.exhibition
              join fetch e.guide
            where e.id = :id
            """)
    Optional<Excursion> findByIdWithDetails(@Param("id") Long id);

    /** Занят ли гид в указанный момент другой экскурсией (кроме экскурсии с id = excludeId). */
    boolean existsByGuideIdAndDateTimeAndIdNot(Long guideId, LocalDateTime dateTime, Long excludeId);

    /** Сколько экскурсий у выставки (для просмотра и проверки перед удалением). */
    long countByExhibitionId(Long exhibitionId);

    /** Сколько экскурсий у гида (для просмотра и проверки перед удалением). */
    long countByGuideId(Long guideId);

    /** Экскурсии выставки раньше указанного момента (проверка при сдвиге даты начала выставки). */
    long countByExhibitionIdAndDateTimeBefore(Long exhibitionId, LocalDateTime dateTime);

    /** Экскурсии выставки не раньше указанного момента (проверка при сдвиге даты окончания выставки). */
    long countByExhibitionIdAndDateTimeGreaterThanEqual(Long exhibitionId, LocalDateTime dateTime);
}
