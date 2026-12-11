

case class Location(var x : Double , var y : Double ) : 
    def distance(other : Location ) : Doulbe = 
        dy = (y - other.y).abs
        dx = (x - other.x).abs
        sqrt(dx^2 + dy^2)

