package be.compuwave.toudin

interface Platform {
	val name: String
}

expect fun getPlatform(): Platform
