/*
 * The SmartQuark Project
 * Copyright (c) Alessio Saltarin, 2021-26
 * This software is licensed under MIT License
 * See LICENSE
 */

package net.littlelite.smartquark.dao

import jakarta.data.repository.CrudRepository
import jakarta.data.repository.Find
import jakarta.data.repository.Query
import jakarta.data.repository.Repository
import net.littlelite.smartquark.model.Person
import java.util.Optional

@Repository
interface PersonDAO : CrudRepository<Person, Int>
{
    @Query("SELECT DISTINCT p FROM Person p LEFT JOIN FETCH p.phoneNumbers")
    fun findAllWithPhones(): List<Person>

    @Query("SELECT p FROM Person p LEFT JOIN FETCH p.phoneNumbers WHERE p.id = :id")
    fun findByIdWithPhones(id: Int): Optional<Person>

    @Find
    fun findByName(name: String): List<Person>

    @Find
    fun findBySurname(surname: String): List<Person>

    @Query("SELECT DISTINCT p FROM Person p LEFT JOIN FETCH p.phoneNumbers WHERE p.age <= :ageMax AND p.age >= :ageMin")
    fun findByAge(ageMin: Int, ageMax: Int): List<Person>

    @Query("SELECT COUNT(p) FROM Person p")
    fun countAll(): Long
}