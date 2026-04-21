package com.umrahcalc.pro.domain

/**
 * Validates template input before saving.
 * WHY: AppModules referenced TemplateValidator but it didn't exist,
 * causing a compile error. TemplateViewModel doesn't use it so we
 * keep it as a lightweight validator to satisfy DI wiring.
 */
class TemplateValidator {
    fun validateName(name: String): List<String> {
        val errors = mutableListOf<String>()
        if (name.isBlank()) errors += "Template name cannot be empty"
        if (name.length > 100) errors += "Template name must be 100 characters or fewer"
        return errors
    }

    fun isValid(name: String): Boolean = validateName(name).isEmpty()
}
