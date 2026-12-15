package com.valsagnapps.dndapp.domain

class SpellNotFoundException(id: String) : RuntimeException("Spell $id not found")
