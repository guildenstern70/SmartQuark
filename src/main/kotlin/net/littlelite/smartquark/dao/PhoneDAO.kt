/*
 * The SmartQuark Project
 * Copyright (c) Alessio Saltarin, 2021-26
 * This software is licensed under MIT License
 * See LICENSE
 */

package net.littlelite.smartquark.dao

import jakarta.data.repository.CrudRepository
import jakarta.data.repository.Repository
import net.littlelite.smartquark.model.Phone

@Repository
interface PhoneDAO : CrudRepository<Phone, Int>
