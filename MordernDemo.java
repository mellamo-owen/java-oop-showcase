// SEALED: restricts who can extend
sealed interface Shape permits Circle, Square, Triangle {}

record Circle(double radius) implements Shape {
    Circle {
        if (radius <= 0) throw new IllegalArgumentException("radius must be > 0");
    }
}
record Square(double side) implements Shape {
    Square {
        if (side <= 0) throw new IllegalArgumentException("side must be > 0");
    }
}
record Triangle(double a, double b, double c) implements Shape {
    Triangle {
        if (a + b <= c || a + c <= b || b + c <= a)
            throw new IllegalArgumentException("invalid triangle sides");
    }
}

public class ModernDemo {
    // EXHAUSTIVE pattern matching on sealed type
    static double area(Shape s) {
        return switch (s) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Square sq -> sq.side() * sq.side();
            case Triangle t -> {
                double p = (t.a() + t.b() + t.c()) / 2;
                yield Math.sqrt(p * (p - t.a()) * (p - t.b()) * (p - t.c()));
            }
        };
    }

    public static void main(String[] args) {
        var shapes = new Shape[] {
            new Circle(2),
            new Square(3),
            new Triangle(3, 4, 5)
        };
        for (Shape s : shapes) {
            System.out.printf("%s -> area = %.2f%n", s, area(s));
        }
    }
}