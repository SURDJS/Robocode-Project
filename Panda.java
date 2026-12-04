package Panda;

import robocode.*;
import java.awt.Color;
import static robocode.util.Utils.normalRelativeAngleDegrees;

public class Panda extends Robot 
{
    int gunTurn = -90;
    boolean sentryFound = false;
    char newSide;
    char currentSide = '?';

    boolean navigating = false; 

    // Variables for the X and Y coordinates of the sentry bot
    double sentryX = -1;
    double sentryY = -1;

    public void run() 
    {
        double targetX = 400; // Set X to 400
        double targetY = 400; // Set Y to 400

        double dx; // The difference along the X axis between our robot and the target coordinates
        double dy; // The difference along the Y axis between our robot and the target coordinates
        double angleToTarget; // The angle from our robot to the target coordinate
        double targetTurn; // The angle our robot needs to turn to face the target coordinates
        double headingToTarget; // Face towards target coordinates

        // Set colours
        setBodyColor(Color.black);
        setGunColor(Color.white);
        setRadarColor(Color.white);
        setBulletColor(Color.green);
        setScanColor(Color.white);

        // Radar keeps spinning until it finds the sentry bot
        while (!sentryFound) 
        {
            turnRadarRight(360);

        } // end while()

        if (sentryX < 400 && sentryY > 400)  // If sentry bot is in top left quadrant, move to bottom right quadrant
        {
            targetX = 550; targetY = 250;
        } 
        else if (sentryX > 400 && sentryY > 400) // If sentry bot is in top right quadrant, move to bottom left quadrant
        {
            targetX = 250; targetY = 250;
        } 
        else if (sentryX < 400 && sentryY < 400) // If sentry bot is in bottom left quadrant, move to top right quadrant
        {
            targetX = 550; targetY = 550;
        } 
        else if (sentryX > 400 && sentryY < 400) // If sentry bot is in bottom right quadrant, move to top left quadrant
        {
            targetX = 250; targetY = 550;

        } // end if

        dx = targetX - getX(); // Calculate the distance from our X coordinate to the target X coordinate
        dy = targetY - getY(); // Calculate the distance from our Y coordinate to the target Y coordinate

        angleToTarget = Math.toDegrees(Math.atan2(dy, dx)); // Calculates the angle to the target coordinates
        headingToTarget = 90.0 - angleToTarget; // Face towards target coordinates
        targetTurn = normalRelativeAngleDegrees(headingToTarget - getHeading()); // Normalizes the turn to the shortest path 
		
        navigating = true; // Robot is moving so stop scanning

        turnRight(targetTurn); // Robot turns facing the target
        ahead(Math.hypot(dx, dy)); // Calculate the hypotenuse to the x and y points, and move to it

        navigating = false; // Robot stopped moving so start scanning again

        turnGunRight(gunTurn); // Set up gun

        // Dodge and adjust our gun so it is always facing the enemy
        while (true) 
        {
            ahead(200);
            if (currentSide != '?' && currentSide != newSide) { turnGunRight(180); currentSide = newSide; }

            turnRadarRight(360);
            if (currentSide != '?' && currentSide != newSide) { turnGunRight(180); currentSide = newSide; }

            back(200);
            if (currentSide != '?' && currentSide != newSide) { turnGunRight(180); currentSide = newSide; }

            turnRadarRight(-360);
            if (currentSide != '?' && currentSide != newSide) { turnGunRight(180); currentSide = newSide; }

        } // end while()

    } // end run()

    public void onScannedRobot(ScannedRobotEvent e) 
    {
        double angle; // Angle to scanned robot
        double scanX; // Scanned robot's X
        double scanY; // Scanned robot's Y

        if (navigating && !e.isSentryRobot()) // Stop robot from getting distracted by enemy while moving to coordinates
        {
            return;   

        } // end if

        // Calculate position of scanned robot
        angle = Math.toRadians((getHeading() + e.getBearing()) % 360);
        scanX = getX() + Math.sin(angle) * e.getDistance();
        scanY = getY() + Math.cos(angle) * e.getDistance();

        if (e.isSentryRobot()) // If it is sentry bot...
        {
            sentryX = scanX; // Update the sentry bot's X coordinate
            sentryY = scanY; // Update sentry bot's Y coordinate

            sentryFound = true; // Ends search for sentry bot in run()

            return; // Don't shoot sentry bot

        } // end if 

        if (e.getBearing() < 0) // Lock onto enemy robot
        {
            turnRight(e.getBearing() + 90);
            gunTurn = -90;
            newSide = 'L'; // At a negative bearing, gun is on the left

        } 

        else 
        {
            turnRight(e.getBearing() - 90);
            gunTurn = 90;
            newSide = 'R'; // At a positive bearing, gun is on the right
        }

        if (currentSide == '?') { currentSide = newSide; } // Assigns newSide to currentSide for the first time only, this will be used in run to adjust gun

        if (getGunHeat() == 0) // If gun heat is 0, then shoot. The closer the distance, the higher the fire rate.
        {
			if(e.getDistance() < 100) fire(3);
			else if(e.getDistance() < 200) fire(2.6);
			else if(e.getDistance() < 300) fire(2.3);
			else if(e.getDistance() < 400) fire(1.9);
			else if(e.getDistance() < 600) fire(1.5);
			else fire(1);
        } // end getGunHeat()

    } // end onScannedRobot()

    public void onWin(WinEvent event) // Victory celebration
    {
        turnRight(360);
        turnGunLeft(360);

    } // end onWin()

} // end public class
