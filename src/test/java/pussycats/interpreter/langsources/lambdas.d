// 1. Closure with mutable state (Counter factory)
var makeCounter := func(start, step) is
    var count := start
    return func() is
        var current := count
        count := count + step
        return current
    end
end

var nextEven := makeCounter(0, 2)
print "nextEven() #1 = ", nextEven()    // 0
print "nextEven() #2 = ", nextEven()    // 2
print "nextEven() #3 = ", nextEven()    // 4


// 2. Currying & Partial Application (3 levels of nested closures)
var volume := func(l) => func(w) => func(h) => l * w * h

var baseArea := volume(5)(4)
print "volume(5)(4)(3) = ", baseArea(3)   // 60
print "volume(2)(3)(4) = ", volume(2)(3)(4) // 24


// 3. Y-combinator / Anonymous recursion (Factorial without named function)
var factorial := func(n) is
    var helper := func(self, k) is
        if k <= 1 => return 1
        return k * self(self, k - 1)
    end
    return helper(helper, n)
end

print "factorial(5) = ", factorial(5)   // 120


// 4. Higher-order function pipeline with branching & multiple lambdas
var conditionalApply := func(pred, onTrue, onFalse) => func(x) is
    if pred(x) then
        return onTrue(x)
    else
        return onFalse(x)
    end
end

var isPositive := func(x) => x > 0
var double := func(x) => x * 2
var negate := func(x) => -x

var transform := conditionalApply(isPositive, double, negate)
print "transform(7) = ", transform(7)     // 14
print "transform(-4) = ", transform(-4)
