## ADDED Requirements

### Requirement: Prayer times rows
Settings SHALL show, under Reminders, a Prayer times row with the city that opens the prayer times,
and a Prayer times setup row with the calculation method that opens the setup.

#### Scenario: No city
- **GIVEN** no city was chosen
- **WHEN** the person opens Settings
- **THEN** the Prayer times row reads "Set your city"

### Requirement: Prayer times credits
Settings SHALL credit GeoNames, Miqat and adhan-kotlin.

#### Scenario: Credit shown
- **WHEN** the person scrolls Settings to the credits
- **THEN** GeoNames and its CC BY 4.0 licence are named
