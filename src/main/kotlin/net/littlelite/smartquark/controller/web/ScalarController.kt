/*
 * The SmartQuark Project
 * Copyright (c) Alessio Saltarin, 2021-26
 * This software is licensed under MIT License
 * See LICENSE
 */

package net.littlelite.smartquark.controller.web

import io.quarkus.qute.Template
import io.quarkus.qute.TemplateInstance
import jakarta.enterprise.context.RequestScoped
import jakarta.inject.Inject
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/scalar")
@RequestScoped
class ScalarController @Inject constructor(
    private val scalar: Template
) {
    @GET
    @Produces(MediaType.TEXT_HTML)
    fun getScalarDocs(): TemplateInstance {
        return this.scalar.instance()
    }
}
