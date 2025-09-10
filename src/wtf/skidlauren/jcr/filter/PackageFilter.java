package wtf.skidlauren.jcr.filter;

public class PackageFilter {
    private final String prefix;

    public PackageFilter(String filter) {
        this.prefix = filter == null ? null : filter.replace('.', '/');
    }

    public boolean test(String internalName) {
        return prefix == null || internalName.startsWith(prefix);
    }
}
