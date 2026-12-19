package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.CombatActionNotAllowedException
import com.valsagnapps.dndapp.domain.SpellNotFoundException
import com.valsagnapps.dndapp.domain.SpellbookRuleException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class ApiExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(CharacterNotFoundException::class)
    fun handleNotFound(ex: CharacterNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(SpellNotFoundException::class)
    fun handleSpellNotFound(ex: SpellNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message)

    // Acciones que el estado del personaje no permite ahora (curar a un muerto, ...).
    @ExceptionHandler(CombatActionNotAllowedException::class)
    fun handleActionNotAllowed(ex: CombatActionNotAllowedException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message)

    // Spells que las reglas no dejan agregar o preparar: `reason` dice por qué, y la app ofrece agregarlo como extra.
    @ExceptionHandler(SpellbookRuleException::class)
    fun handleSpellbookRule(ex: SpellbookRuleException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message).apply {
            setProperty("reason", ex.violation.name)
        }

    // Reglas de dominio violadas (los require() de los modelos).
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidArgument(ex: IllegalArgumentException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message)
}
