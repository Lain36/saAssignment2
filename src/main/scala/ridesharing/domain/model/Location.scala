

case class Location(var x : Double , var y : Double ) : 
    def distance(other : Location ) : Double = 
        val dy = (y - other.y).abs
        val dx = (x - other.x).abs
        math.sqrt(math.pow(dx, 2.0) + math.pow(dy, 2.0))

