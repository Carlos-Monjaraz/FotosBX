package com.carlosmonjaraz.fotosbx.core.arch

fun interface UseCase<in Params, out ReturnValue> {
    fun execute(params: Params): ReturnValue
}
