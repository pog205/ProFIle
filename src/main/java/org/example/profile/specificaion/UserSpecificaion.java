package org.example.profile.specificaion;

import javax.management.relation.Role;

import org.example.profile.entity.User;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder.In;

public class UserSpecificaion {
    public static Specification<User> findBy(String fullname, Integer roleId) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();
            if (fullname != null && !fullname.isEmpty()) {
                String[] keyword = fullname.trim().split("\\s+");
                var orPredicate = criteriaBuilder.disjunction();
                for (String word : keyword) {
                    if (!word.isEmpty()) {
                        orPredicate = criteriaBuilder.or(orPredicate,
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")),
                                        "%" + word.toLowerCase() + "%"),
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("phoneNumber")),
                                        "%" + word.toLowerCase() + "%"),
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("email")),
                                        "%" + word.toLowerCase() + "%"),
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("username")),
                                        "%" + word.toLowerCase() + "%"));
                    }
                }
                predicates = criteriaBuilder.and(predicates, orPredicate);
            }
            if (roleId != null) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.equal(root.get("role").get("id"), roleId));
            }
            return predicates;
        };
    }
}
