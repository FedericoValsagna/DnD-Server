package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.domain.Exhaustion
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

private const val MAX_EXHAUSTION = Exhaustion.MAX.toLong()

data class UpdateExhaustionRequest(@field:Min(0) @field:Max(MAX_EXHAUSTION) val exhaustion: Int)

data class UpdateInspirationRequest(val inspiration: Boolean)
