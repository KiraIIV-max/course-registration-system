package com.courseregistration.course.specification;

import com.courseregistration.course.entity.Course;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CourseSpecification {

    private CourseSpecification() {
    }

    public static Specification<Course> withFilters(
            String keyword,
            String semester,
            Boolean available,
            Integer creditHours,
            String instructorName) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("archived")));

            // 1. Search by title or course code
            if (keyword != null && !keyword.isBlank()) {

                String pattern = containsPattern(keyword);

                predicates.add(cb.or(
                        cb.like(
                                cb.lower(root.<String>get("title")),
                                pattern,
                                '\\'
                        ),
                        cb.like(
                                cb.lower(root.<String>get("courseCode")),
                                pattern,
                                '\\'
                        )
                ));
            }

            // 2. Filter by semester
            if (semester != null && !semester.isBlank()) {

                predicates.add(cb.equal(
                        cb.lower(root.<String>get("semester")),
                        semester.trim().toLowerCase(Locale.ROOT)
                ));
            }

            // 3. Filter by availability
            if (available != null) {

                if (available) {

                    predicates.add(cb.lt(
                            root.<Integer>get("seatsTaken"),
                            root.<Integer>get("capacity")
                    ));

                } else {

                    predicates.add(cb.ge(
                            root.<Integer>get("seatsTaken"),
                            root.<Integer>get("capacity")
                    ));
                }
            }

            // 4. Filter by credit hours
            if (creditHours != null) {

                predicates.add(cb.equal(
                        root.<Integer>get("creditHours"),
                        creditHours
                ));
            }

            // 5. Filter by instructor name
            if (instructorName != null
                    && !instructorName.isBlank()) {

                predicates.add(cb.like(
                        cb.lower(
                                root.<String>get("instructorName")
                        ),
                        containsPattern(instructorName),
                        '\\'
                ));
            }

            // Combine all active filters using AND
            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    // Escape SQL LIKE wildcard characters
    private static String containsPattern(String value) {

        String escaped = value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");

        return "%" + escaped + "%";
    }
}