# Bikepacking Route Splitter

This program accepts a GPX file for an entire bikepacking trip, and outputs and summary of each day of that trip determined by the distance requested by the user.

[Video Walkthrough](https://www.youtube.com/watch?v=1UqC0yAgGBU)

## The Problem

When searching for bikepacking routes online, most of the GPX files I find will be for an entire multi day trip. Because of this, I've had to manually search through files to try to find good individual day segments that contained relatively equivalent and manageable distance and elevations.

## How It Works

This program accepts a GPX file, and parses it into an arraylist of gps points. The program then uses the haversine formula to calculate the total route distance. With this distance, the program splits the route among different days, allowing for the program to then calculate each day's distance with the same formula, along with it's elevations gain & loss, which the program returns to the user in the form of a stylized chart.

![System diagram](docs/System-Flowchart.png)

## Tech Stack

- **Language:** Java
- **Libraries:** java.io, javax.xml.parsers, org.w3c.dom, org.xml.sax

## Setup & Usage

Once you've cloned the repo, you will see multiple folders within the project. You may place your own GPX files in the "data" folder if you wish to try the program on your own files. Once you want to run the program, you simply open a terminal at the src folder, and within the terminal run a command with the style of the examples with your desired file and distances.

```bash
java main.java "file_name.gpx" [Double KM target]
```

```bash
java main.java "GAWR-Steel.gpx" 80
```

```bash
java main.java "Michigan Expedition.gpx" 97.5
```

```bash
java main.java "Tour Divide 2026.gpx" 160.93
```

## Roadmap

- [x] Better distance splits to allow for more even day distances
- [ ] Output each day segment as its own GPX
- [ ] Split routes by elevation/distance difficulty combo
- [ ] NPS Campsite Toggle



## Author

Nate Bergmann, https://github.com/Nate-Berg
