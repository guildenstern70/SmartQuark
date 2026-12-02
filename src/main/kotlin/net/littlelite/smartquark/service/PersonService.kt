/*
 * The SmartQuark Project
 * Copyright (c) Alessio Saltarin, 2021-26
 * This software is licensed under MIT License
 * See LICENSE
 */

package net.littlelite.smartquark.service

import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import net.littlelite.smartquark.dao.PersonDAO
import net.littlelite.smartquark.dao.PhoneDAO
import net.littlelite.smartquark.dto.PatchPersonDTO
import net.littlelite.smartquark.dto.PersonDTO
import net.littlelite.smartquark.dto.PhoneDTO
import net.littlelite.smartquark.model.Person
import org.slf4j.Logger
import org.slf4j.LoggerFactory


@ApplicationScoped
class PersonService(private val personDAO: PersonDAO,
                          private val phoneDAO: PhoneDAO)
{

    private val logger: Logger = LoggerFactory.getLogger(PersonService::class.java)

    fun getAllPersons() : List<PersonDTO> =
        this.personDAO.findAllWithPhones().map { PersonDTO.fromPerson(it) }

    fun getAllPhones(): List<PhoneDTO> =
        this.phoneDAO.findAll().toList().map { PhoneDTO.fromPhone(it) }

    @Transactional
    fun addPerson(personDTO: PersonDTO): PersonDTO
    {
        val person = this.personDAO.insert(personDTO.toPerson())
        val phones = person.getPhones().toList()
        if (phones.isNotEmpty())
        {
            this.phoneDAO.insertAll(phones)
        }
        return PersonDTO.fromPerson(person)
    }

    @Transactional
    fun addPerson(name: String, surname: String, age: Int, phones: Set<PhoneDTO>): Person
    {
        val person = Person(name, surname, age)
        phones.forEach { person.addPhone(it.toPhone()) }
        this.personDAO.insert(person)
        val savedPhones = person.getPhones().toList()
        if (savedPhones.isNotEmpty())
        {
            this.phoneDAO.insertAll(savedPhones)
        }
        return person  // now with ID
    }

    fun getPersonCount(): Long
    {
        try
        {
            return this.personDAO.countAll()
        }
        catch (_: Exception)
        {
            logger.warn("Cannot find persons in DB. Maybe it's empty?")
            return 0L
        }
    }

    fun getPerson(id: Int): PersonDTO?
    {
        val person = this.personDAO.findByIdWithPhones(id).orElse(null) ?: return null
        return PersonDTO.fromPerson(person)
    }

    fun getPhonesByPersonId(personId: Int): List<PhoneDTO>?
    {
        val person = this.personDAO.findByIdWithPhones(personId).orElse(null) ?: return null
        return person.getPhones().map { PhoneDTO.fromPhone(it) }
    }

    @Transactional
    fun deletePerson(personId: Int): Boolean
    {
        val person = this.personDAO.findByIdWithPhones(personId).orElse(null) ?: return false
        val phones = person.getPhones().toList()
        if (phones.isNotEmpty())
        {
            this.phoneDAO.deleteAll(phones)
        }
        this.personDAO.delete(person)
        return true
    }

    @Transactional
    fun patchPerson(personId: Int, patch: PatchPersonDTO): PersonDTO?
    {
        val person = this.personDAO.findByIdWithPhones(personId).orElse(null) ?: return null
        val existingPhones = person.getPhones().toList()
        // apply changes (phones replacement included in PatchPersonDTO.applyTo)
        patch.applyTo(person)
        this.personDAO.update(person)
        if (patch.phones != null)
        {
            if (existingPhones.isNotEmpty())
            {
                this.phoneDAO.deleteAll(existingPhones)
            }
            val newPhones = person.getPhones().toList()
            if (newPhones.isNotEmpty())
            {
                this.phoneDAO.insertAll(newPhones)
            }
        }
        return PersonDTO.fromPerson(person)
    }

    @Transactional
    fun putPerson(personId: Int, personDTO: PersonDTO): PersonDTO?
    {
        val person = this.personDAO.findByIdWithPhones(personId).orElse(null) ?: return null

        // full replace of scalar fields
        person.name = personDTO.name
        person.surname = personDTO.surname
        person.age = personDTO.age

        // replace phones completely
        val existing = person.getPhones().toList()
        existing.forEach { person.removePhone(it) }
        if (existing.isNotEmpty())
        {
            this.phoneDAO.deleteAll(existing)
        }
        personDTO.phones.forEach { person.addPhone(it.toPhone()) }
        this.personDAO.update(person)
        val newPhones = person.getPhones().toList()
        if (newPhones.isNotEmpty())
        {
            this.phoneDAO.insertAll(newPhones)
        }

        return PersonDTO.fromPerson(person)
    }

    @Transactional
    fun replacePhones(personId: Int, phones: List<PhoneDTO>): List<PhoneDTO>?
    {
        val person = this.personDAO.findByIdWithPhones(personId).orElse(null) ?: return null

        // replace phones completely
        val existing = person.getPhones().toList()
        existing.forEach { person.removePhone(it) }
        if (existing.isNotEmpty())
        {
            this.phoneDAO.deleteAll(existing)
        }
        phones.forEach { person.addPhone(it.toPhone()) }
        val newPhones = person.getPhones().toList()
        if (newPhones.isNotEmpty())
        {
            this.phoneDAO.insertAll(newPhones)
        }

        // return updated list as DTOs
        return person.getPhones().map { PhoneDTO.fromPhone(it) }
    }

    fun findByAge(ageMin: Int, ageMax: Int): List<PersonDTO>
    {
        return this.personDAO
                .findByAge(ageMin, ageMax)
                .map { PersonDTO.fromPerson(it) }
    }

}