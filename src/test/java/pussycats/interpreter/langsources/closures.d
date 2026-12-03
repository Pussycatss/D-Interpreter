// Closure test: Independent state isolation & multiple captured variables
var makeAccumulator := func(initial, multiplier) is
    var total := initial

    // Returns a closure that captures both 'total' (mutable) and 'multiplier'
    return func(x) is
        total := total + (x * multiplier)
        return total
    end
end

// Create two independent closures with their own environments
var accA := makeAccumulator(10, 2)
var accB := makeAccumulator(100, 10)

print "accA(5) = ", accA(5)     // 10 + (5 * 2) = 20
print "accA(3) = ", accA(3)     // 20 + (3 * 2) = 26

// accB must have its own separate 'total' and 'multiplier'
print "accB(5) = ", accB(5)     // 100 + (5 * 10) = 150
print "accA(1) = ", accA(1)     // 26 + (1 * 2) = 28 (accA state is untouched by accB)
