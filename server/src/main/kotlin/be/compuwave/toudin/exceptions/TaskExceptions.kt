package be.compuwave.toudin.exceptions

import kotlin.uuid.Uuid


class TaskNotFoundException(id: String) : RuntimeException("Task with id [$id] not found") {
    constructor(id: Uuid) : this(id.toString())
}

class TaskConflictException : RuntimeException()
