// 1. Function returning a tuple
var makePair := func(x, y) => {x + 1, y * 2}
var pair := makePair(10, 5)
print "makePair(10, 5) = ", pair          // {11, 10}


// 2. Tuple returning a function
var add := func(a, b) => a + b
var sub := func(a, b) => a - b
var ops := {add, sub}

var f := ops.1
print "ops.1(10, 3) = ", f(10, 3)         // 13
print "ops.2(10, 3) = ", ops.2(10, 3)     // 7


// 3. Nested tuples with functions
var makeMathBox := func(factor) => {
    factor,
    {
        func(x) => x * factor,
        func(x) => x + factor
    }
}

var box := makeMathBox(5)
var mulFn := box.2.1
print "mulFn(10) = ", mulFn(10)           // 50
print "box.2.2(10) = ", box.2.2(10)
