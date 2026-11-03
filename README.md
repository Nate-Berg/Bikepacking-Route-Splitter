# Bikepacking Route Splitter

This program accepts a GPX file for an entire bikepacking trip, and outputs and summary of each day of that trip determined by the distance requested by the user.

## The Problem

When searching for bikepacking routes online, most of the GPX files I find will be for an entire multi day trip. Because of this, I've had to manually search through files to try to find good individual day segments that contained relatively equivalent and manageable distance and elevations.

## How It Works

This program accepts a GPX file, and parses it into an array of points. The program then uses the haversine formula to calculate the total route distance. With this distance, the program splits the route among different days, allowing for the program to then calculate each day's distance with the same formula, along with it's elevations gain & loss, which the program returns to the user in the form of a stylized chart.

![System diagram](docs/System-Flowchart.png)

## Tech Stack

- **Language:** Java
- **Libraries:** xml.parsers, nio.file

## Setup

Step-by-step: how does someone who just cloned your repo get it
running?

[Undetermined]

## Usage

How to actually run the thing, with examples.

[Undetermined]

## Roadmap

- [ ] NPS Toggle
- [ ] Split routes by elevation/distance difficulty combo
- [ ] Output each day segment as its own GPX
- [ ] Better distance splits to allow for more even day distances


## Author

Nate Bergmann, https://github.com/Nate-Berg