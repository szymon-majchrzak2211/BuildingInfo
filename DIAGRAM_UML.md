```mermaid
%%{init: {
'fontFamily':'Consolas, Courier New'}}%%
classDiagram
    %% ======= CLASSES =======
    class Location {
        <<interface>>
        +getID(): String
        +getName(): String
        +getArea(): float
        +getCube(): float
        +getHeating(): float
        +getLight(): float
    }
    
    class Room {
        +area: float
        +cube: float
        +heating: float
        +light: float
    }

    class Floor {
        -List~Room~ rooms
        +addRoom(Room)
        +removeRoom(Room)
    }

    class Building {
        -List~Floor~ floors
        +addFloor(Floor)
        +removeFloor(Floor)
    }

    class LocationDecorator {
        <<abstract>>
        -location: Location
    }

    class HeatingCostDecorator {
        +getTotalCost(): float
    }

    class LightingCostDecorator {
        +getTotalCost(): float
    }


    Room ..|> Location
    Floor ..|> Location
    Building ..|> Location

    Room "0..*" --* "1" Floor : contains
    Floor "0..*" --* "1" Building : contains

    Location <|-- LocationDecorator
    Location <--o LocationDecorator : component

    LocationDecorator <|-- HeatingCostDecorator
    LocationDecorator <|-- LightingCostDecorator
```