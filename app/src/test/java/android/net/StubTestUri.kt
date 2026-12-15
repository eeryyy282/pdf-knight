package android.net

import android.os.Parcel

/**
 * Package-scoped test subclass of [Uri] allocated via reflection in JVM unit tests.
 */
class StubTestUri : Uri() {
    override fun buildUpon(): Builder = error("Unused in test")
    override fun getAuthority(): String? = null
    override fun getEncodedAuthority(): String? = null
    override fun getEncodedFragment(): String? = null
    override fun getEncodedPath(): String? = null
    override fun getEncodedQuery(): String? = null
    override fun getEncodedSchemeSpecificPart(): String? = null
    override fun getEncodedUserInfo(): String? = null
    override fun getFragment(): String? = null
    override fun getHost(): String? = null
    override fun getLastPathSegment(): String? = null
    override fun getPath(): String? = null
    override fun getPathSegments(): MutableList<String> = mutableListOf()
    override fun getPort(): Int = -1
    override fun getQuery(): String? = null
    override fun getScheme(): String = "content"
    override fun getSchemeSpecificPart(): String? = null
    override fun getUserInfo(): String? = null
    override fun isHierarchical(): Boolean = true
    override fun isOpaque(): Boolean = false
    override fun isRelative(): Boolean = false
    override fun normalizeScheme(): Uri = this
    override fun toString(): String = "content://test"
    override fun describeContents(): Int = 0
    override fun writeToParcel(dest: Parcel, flags: Int) = Unit
}
