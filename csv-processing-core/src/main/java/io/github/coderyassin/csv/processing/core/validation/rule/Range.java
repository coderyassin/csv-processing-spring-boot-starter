package io.github.coderyassin.csv.processing.core.validation.rule;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A generic range representation for validation constraints.
 * Supports inclusive/exclusive bounds, unbounded ranges, and type-safe comparisons.
 */
public final class Range<T extends Comparable<T>> implements Predicate<T> {

    public static final class Bound<T extends Comparable<T>> {
        private final T value;
        private final BoundType type;

        private Bound(T value, BoundType type) {
            this.value = value;
            this.type = type;
        }

        public static <T extends Comparable<T>> Bound<T> inclusive(T value) {
            return new Bound<>(Objects.requireNonNull(value), BoundType.INCLUSIVE);
        }

        public static <T extends Comparable<T>> Bound<T> exclusive(T value) {
            return new Bound<>(Objects.requireNonNull(value), BoundType.EXCLUSIVE);
        }

        @SuppressWarnings("unchecked")
        public static <T extends Comparable<T>> Bound<T> unbounded() {
            return (Bound<T>) UNBOUNDED_INSTANCE;
        }

        private static final Bound<?> UNBOUNDED_INSTANCE = new Bound<>(null, BoundType.UNBOUNDED);

        public T getValue() {
            if (type == BoundType.UNBOUNDED) {
                throw new IllegalStateException("Unbounded bound has no value");
            }
            return value;
        }

        public BoundType getType() {
            return type;
        }

        public boolean isInclusive() {
            return type == BoundType.INCLUSIVE;
        }

        public boolean isExclusive() {
            return type == BoundType.EXCLUSIVE;
        }

        public boolean isUnbounded() {
            return type == BoundType.UNBOUNDED;
        }

        public boolean isSatisfiedBy(T testValue, boolean isLowerBound) {
            if (isUnbounded()) {
                return true;
            }

            int comparison = testValue.compareTo(value);

            if (isLowerBound) {
                return isInclusive() ? comparison >= 0 : comparison > 0;
            } else {
                return isInclusive() ? comparison <= 0 : comparison < 0;
            }
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Bound)) return false;
            Bound<?> bound = (Bound<?>) o;
            return Objects.equals(value, bound.value) && type == bound.type;
        }

        @Override
        public int hashCode() {
            return Objects.hash(value, type);
        }

        @Override
        public String toString() {
            switch (type) {
                case INCLUSIVE: return "[" + value;
                case EXCLUSIVE: return "(" + value;
                case UNBOUNDED: return "(-∞";
                default: throw new IllegalStateException("Unknown bound type");
            }
        }
    }

    private final Bound<T> lowerBound;
    private final Bound<T> upperBound;
    private final Comparator<T> comparator;

    /**
     * Private constructor. Use factory methods or Builder.
     */
    private Range(Bound<T> lowerBound, Bound<T> upperBound, Comparator<T> comparator) {
        this.lowerBound = Objects.requireNonNull(lowerBound, "Lower bound cannot be null");
        this.upperBound = Objects.requireNonNull(upperBound, "Upper bound cannot be null");
        this.comparator = comparator != null ? comparator : Comparator.naturalOrder();

        validateBounds();
    }

    private void validateBounds() {
        if (!lowerBound.isUnbounded() && !upperBound.isUnbounded()) {
            T lowerValue = lowerBound.getValue();
            T upperValue = upperBound.getValue();

            int comparison = comparator.compare(lowerValue, upperValue);

            if (comparison > 0) {
                throw new IllegalArgumentException(
                        String.format("Lower bound %s must not exceed upper bound %s", lowerValue, upperValue));
            }

            if (comparison == 0 && (lowerBound.isExclusive() || upperBound.isExclusive())) {
                throw new IllegalArgumentException(
                        "Range is empty: lower and upper bounds are equal but at least one is exclusive");
            }
        }
    }

    // =========================================================================
    // FACTORY METHODS
    // =========================================================================

    /**
     * Creates a range that accepts any value (unbounded).
     */
    public static <T extends Comparable<T>> Range<T> all() {
        // TODO
        //return new Range<>(Bound.unbounded(), Bound.unbounded(), Comparator.naturalOrder());
        return null;
    }

    /**
     * Creates a range with only a lower bound (inclusive).
     */
    public static <T extends Comparable<T>> Range<T> atLeast(T lower) {
        return new Range<>(Bound.inclusive(lower), Bound.unbounded(), Comparator.naturalOrder());
    }

    /**
     * Creates a range with only an upper bound (inclusive).
     */
    public static <T extends Comparable<T>> Range<T> atMost(T upper) {
        return new Range<>(Bound.unbounded(), Bound.inclusive(upper), Comparator.naturalOrder());
    }

    /**
     * Creates a closed range [lower, upper].
     */
    public static <T extends Comparable<T>> Range<T> closed(T lower, T upper) {
        return new Range<>(Bound.inclusive(lower), Bound.inclusive(upper), Comparator.naturalOrder());
    }

    /**
     * Creates an open range (lower, upper).
     */
    public static <T extends Comparable<T>> Range<T> open(T lower, T upper) {
        return new Range<>(Bound.exclusive(lower), Bound.exclusive(upper), Comparator.naturalOrder());
    }

    /**
     * Creates a range [lower, upper).
     */
    public static <T extends Comparable<T>> Range<T> closedOpen(T lower, T upper) {
        return new Range<>(Bound.inclusive(lower), Bound.exclusive(upper), Comparator.naturalOrder());
    }

    /**
     * Creates a range (lower, upper].
     */
    public static <T extends Comparable<T>> Range<T> openClosed(T lower, T upper) {
        return new Range<>(Bound.exclusive(lower), Bound.inclusive(upper), Comparator.naturalOrder());
    }

    /**
     * Creates a singleton range containing only one value.
     */
    public static <T extends Comparable<T>> Range<T> singleton(T value) {
        return closed(value, value);
    }

    /**
     * Creates a range greater than the given value.
     */
    public static <T extends Comparable<T>> Range<T> greaterThan(T lower) {
        return new Range<>(Bound.exclusive(lower), Bound.unbounded(), Comparator.naturalOrder());
    }

    /**
     * Creates a range less than the given value.
     */
    public static <T extends Comparable<T>> Range<T> lessThan(T upper) {
        return new Range<>(Bound.unbounded(), Bound.exclusive(upper), Comparator.naturalOrder());
    }

    // =========================================================================
    // BUILDER PATTERN
    // =========================================================================

    public static class Builder<T extends Comparable<T>> {
        private Bound<T> lowerBound = Bound.unbounded();
        private Bound<T> upperBound = Bound.unbounded();
        private Comparator<T> comparator;

        public Builder() {
            // Default constructor
        }

        public Builder<T> withLowerBound(T value, boolean inclusive) {
            this.lowerBound = inclusive ? Bound.inclusive(value) : Bound.exclusive(value);
            return this;
        }

        public Builder<T> withUpperBound(T value, boolean inclusive) {
            this.upperBound = inclusive ? Bound.inclusive(value) : Bound.exclusive(value);
            return this;
        }

        public Builder<T> withComparator(Comparator<T> comparator) {
            this.comparator = comparator;
            return this;
        }

        public Range<T> build() {
            return new Range<>(lowerBound, upperBound, comparator);
        }
    }

    public static <T extends Comparable<T>> Builder<T> builder() {
        return new Builder<>();
    }

    // =========================================================================
    // ACCESSOR METHODS
    // =========================================================================

    public Bound<T> getLowerBound() {
        return lowerBound;
    }

    public Bound<T> getUpperBound() {
        return upperBound;
    }

    public Comparator<T> getComparator() {
        return comparator;
    }

    public Optional<T> getLowerValue() {
        return lowerBound.isUnbounded() ? Optional.empty() : Optional.of(lowerBound.getValue());
    }

    public Optional<T> getUpperValue() {
        return upperBound.isUnbounded() ? Optional.empty() : Optional.of(upperBound.getValue());
    }

    public boolean hasLowerBound() {
        return !lowerBound.isUnbounded();
    }

    public boolean hasUpperBound() {
        return !upperBound.isUnbounded();
    }

    public boolean isUnbounded() {
        return !hasLowerBound() && !hasUpperBound();
    }

    public boolean isSingleton() {
        if (!hasLowerBound() || !hasUpperBound()) {
            return false;
        }

        T lower = lowerBound.getValue();
        T upper = upperBound.getValue();

        return comparator.compare(lower, upper) == 0 &&
                lowerBound.isInclusive() && upperBound.isInclusive();
    }

    public boolean isEmpty() {
        if (!hasLowerBound() || !hasUpperBound()) {
            return false;
        }

        T lower = lowerBound.getValue();
        T upper = upperBound.getValue();

        int comparison = comparator.compare(lower, upper);

        if (comparison > 0) {
            return true;
        }

        if (comparison == 0) {
            return lowerBound.isExclusive() || upperBound.isExclusive();
        }

        return false;
    }

    // =========================================================================
    // VALIDATION METHODS
    // =========================================================================

    @Override
    public boolean test(T value) {
        Objects.requireNonNull(value, "Value cannot be null");
        return lowerBound.isSatisfiedBy(value, true) &&
                upperBound.isSatisfiedBy(value, false);
    }

    public boolean contains(T value) {
        return test(value);
    }

    public boolean containsAll(Iterable<T> values) {
        for (T value : values) {
            if (!contains(value)) {
                return false;
            }
        }
        return true;
    }

    public boolean isSubsetOf(Range<T> other) {
        boolean lowerCondition;
        if (other.lowerBound.isUnbounded()) {
            lowerCondition = true;
        } else if (this.lowerBound.isUnbounded()) {
            lowerCondition = false;
        } else {
            T thisLower = this.lowerBound.getValue();
            T otherLower = other.lowerBound.getValue();
            int comparison = comparator.compare(thisLower, otherLower);

            if (comparison > 0) {
                lowerCondition = true;
            } else if (comparison < 0) {
                lowerCondition = false;
            } else {
                lowerCondition = !this.lowerBound.isInclusive() || other.lowerBound.isInclusive();
            }
        }

        boolean upperCondition;
        if (other.upperBound.isUnbounded()) {
            upperCondition = true;
        } else if (this.upperBound.isUnbounded()) {
            upperCondition = false;
        } else {
            T thisUpper = this.upperBound.getValue();
            T otherUpper = other.upperBound.getValue();
            int comparison = comparator.compare(thisUpper, otherUpper);

            if (comparison < 0) {
                upperCondition = true;
            } else if (comparison > 0) {
                upperCondition = false;
            } else {
                upperCondition = !this.upperBound.isInclusive() || other.upperBound.isInclusive();
            }
        }

        return lowerCondition && upperCondition;
    }

    public boolean encloses(Range<T> other) {
        return other.isSubsetOf(this);
    }

    public boolean overlaps(Range<T> other) {
        if (this.isEmpty() || other.isEmpty()) {
            return false;
        }

        boolean lowerOverlap = !this.hasUpperBound() || !other.hasLowerBound() ||
                comparator.compare(this.getUpperValue().get(), other.getLowerValue().get()) >= 0;

        boolean upperOverlap = !this.hasLowerBound() || !other.hasUpperBound() ||
                comparator.compare(this.getLowerValue().get(), other.getUpperValue().get()) <= 0;

        return lowerOverlap && upperOverlap;
    }

    // =========================================================================
    // TRANSFORMATION METHODS
    // =========================================================================

    public Range<T> intersection(Range<T> other) {
        if (!overlaps(other)) {
            throw new IllegalArgumentException("Ranges do not intersect");
        }

        Bound<T> newLower;
        if (!this.hasLowerBound()) {
            newLower = other.lowerBound;
        } else if (!other.hasLowerBound()) {
            newLower = this.lowerBound;
        } else {
            T thisLower = this.lowerBound.getValue();
            T otherLower = other.lowerBound.getValue();
            int comparison = comparator.compare(thisLower, otherLower);

            if (comparison > 0) {
                newLower = this.lowerBound;
            } else if (comparison < 0) {
                newLower = other.lowerBound;
            } else {
                boolean inclusive = this.lowerBound.isInclusive() && other.lowerBound.isInclusive();
                newLower = inclusive ? Bound.inclusive(thisLower) : Bound.exclusive(thisLower);
            }
        }

        Bound<T> newUpper;
        if (!this.hasUpperBound()) {
            newUpper = other.upperBound;
        } else if (!other.hasUpperBound()) {
            newUpper = this.upperBound;
        } else {
            T thisUpper = this.upperBound.getValue();
            T otherUpper = other.upperBound.getValue();
            int comparison = comparator.compare(thisUpper, otherUpper);

            if (comparison < 0) {
                newUpper = this.upperBound;
            } else if (comparison > 0) {
                newUpper = other.upperBound;
            } else {
                boolean inclusive = this.upperBound.isInclusive() && other.upperBound.isInclusive();
                newUpper = inclusive ? Bound.inclusive(thisUpper) : Bound.exclusive(thisUpper);
            }
        }

        return new Range<>(newLower, newUpper, comparator);
    }

    public Range<T> span(Range<T> other) {
        if (this.isEmpty()) {
            return other;
        }
        if (other.isEmpty()) {
            return this;
        }

        Bound<T> newLower;
        if (!this.hasLowerBound() || !other.hasLowerBound()) {
            newLower = Bound.unbounded();
        } else {
            T thisLower = this.lowerBound.getValue();
            T otherLower = other.lowerBound.getValue();
            int comparison = comparator.compare(thisLower, otherLower);

            if (comparison <= 0) {
                newLower = this.lowerBound;
            } else {
                newLower = other.lowerBound;
            }
        }

        Bound<T> newUpper;
        if (!this.hasUpperBound() || !other.hasUpperBound()) {
            newUpper = Bound.unbounded();
        } else {
            T thisUpper = this.upperBound.getValue();
            T otherUpper = other.upperBound.getValue();
            int comparison = comparator.compare(thisUpper, otherUpper);

            if (comparison >= 0) {
                newUpper = this.upperBound;
            } else {
                newUpper = other.upperBound;
            }
        }

        return new Range<>(newLower, newUpper, comparator);
    }

    // =========================================================================
    // OBJECT CONTRACT METHODS
    // =========================================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Range)) return false;
        Range<?> range = (Range<?>) o;
        return Objects.equals(lowerBound, range.lowerBound) &&
                Objects.equals(upperBound, range.upperBound) &&
                Objects.equals(comparator, range.comparator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lowerBound, upperBound, comparator);
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "Range[empty]";
        }
        if (isUnbounded()) {
            return "Range[(-∞, +∞)]";
        }

        StringBuilder sb = new StringBuilder("Range[");
        sb.append(lowerBound.toString().substring(1));

        if (hasLowerBound() && hasUpperBound()) {
            sb.append(", ");
        } else {
            sb.append(", ");
        }

        if (upperBound.isInclusive()) {
            sb.append(upperBound.getValue()).append("]");
        } else if (upperBound.isExclusive()) {
            sb.append(upperBound.getValue()).append(")");
        } else {
            sb.append("+∞)");
        }

        return sb.toString();
    }
}