package com.carlosmonjaraz.fotosbx.core.arch

abstract class Mapper<in T1, out T2> {
    abstract fun map(value: T1): T2

    fun mapCollection(values: List<T1>): List<T2> = values.map(::map)
}
