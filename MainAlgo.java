
package com.mycompany.mainalgo;


import java.util.ArrayList; 
import java.util.Scanner; 
import java.io.File;
import java.io.FileNotFoundException; 


public class MainAlgo {
    
    
public static Employee[] EmployeeList = null;
public static ArrayList<Integer>[] subordinates = null; //The array is used to track the supervisor-subordinate relationships between employees


public static void readEmployees() { 
    
Scanner input = new Scanner(System.in); 
System.out.print("Enter the file name: "); 
String fileName = input.next();

try {
File file = new File(fileName);
Scanner employeeCounter = new Scanner(file);


// here we count the numbers of employees to be considered 
int count=0;
while (employeeCounter.hasNextLine()) {
employeeCounter.nextLine();
count++; }
count++; // for root node 
employeeCounter.close();

// important here we Initialize the employee list and subordinates array 
EmployeeList = new Employee[count];
EmployeeList[0] = new Employee();
subordinates = (ArrayList<Integer>[])
        
new ArrayList[count];
for (int i = 0; i < count; i++) {
subordinates[i] = new ArrayList<Integer>();
}


// here we read the employees data 
Scanner read = new Scanner(file); 
while (read.hasNextLine()) {
String str = read.nextLine();
 // split it everytime it see ":" 
 String[] line = str.split(":");
int supervisorId = Integer.parseInt(line[0].trim()); // Supervisor ID 
String name = line[1].trim();
int id = Integer.parseInt(line[2].trim()); // Employee ID 
int skillLevel = Integer.parseInt(line[3].trim()); // Skill level


// Add employee to the list and track their subordinates 
subordinates[supervisorId].add(id);
EmployeeList[id] = new Employee(id, supervisorId, skillLevel, name);
} read.close();}
catch (FileNotFoundException e) {} 

}

public static boolean isSupervisor(int supervisorId, int employeeId) { 
int i = employeeId;
// if the employee has a supervisor, or it reached the root 
// compare to check
if (EmployeeList[i].supervisorId == supervisorId) {
return true; }

return false; 
}


    public static void dynamicProgramming() {    // Arrays to store max skill level and chosen employees.
    long startTime = System.currentTimeMillis();
    double[] maxSkill = new double[EmployeeList.length];    
    String[] chosenEmployees = new String[EmployeeList.length];
      int higherSkill = 0;
      int lowerSkill = 0;
    // Calculate using dynamic programming (bottom-up approach)
    for (int i = EmployeeList.length - 1; i >= 1; i--) {        // Skip if EmployeeList[i] is null
        if (EmployeeList[i] == null) {            
            continue;
        }
        double bestSkill = EmployeeList[i].skillLevel;
        String bestTeam = EmployeeList[i].name;
        // Try forming a team of the current employee with each valid subordinate
        for (int j = i + 1; j < EmployeeList.length; j++) {            // Skip if EmployeeList[j] is null
            if (EmployeeList[j] == null) {                
                continue;
            }
            // Check the constraint that no employee is part of the same team as their immediate superior            
            if (!isSupervisor(i, j) && !isSupervisor(j, i)) {
                double skillLevelPair = EmployeeList[i].skillLevel + EmployeeList[j].skillLevel ;
                String teamPair = EmployeeList[i].name + ", " + EmployeeList[j].name;
                // Update the current best team if we find a better pair so far
                if (skillLevelPair > bestSkill) {                    
                    bestSkill = skillLevelPair;
                    bestTeam = teamPair;
                }}}
        // Store the employee's best skill level and team
        maxSkill[i] = bestSkill;        
        chosenEmployees[i] = bestTeam;
    }
    double optimalSkill = 0; // Find the maximum skill among all pairs    
    String optimalTeam = ""; 
    for (int i = 1; i < maxSkill.length; i++) {
        if (maxSkill[i] > optimalSkill) {
            optimalSkill = maxSkill[i];            
            optimalTeam = chosenEmployees[i];
           String[] teamMembers = optimalTeam.split(", ");
            if (teamMembers.length == 2) {
                int index1 = findIndexByName(teamMembers[0]);
                int index2 = findIndexByName(teamMembers[1]); // after extracting the names we use it to find who has the higher and lower skill
                higherSkill = Math.max((int) EmployeeList[index1].skillLevel, (int) EmployeeList[index2].skillLevel);
                lowerSkill = Math.min((int) EmployeeList[index1].skillLevel, (int) EmployeeList[index2].skillLevel);
            }}}
    // Display the optimal team and total skill level
    System.out.println("Using Dynamic Programming : ");    
    System.out.println("• Optimal Team :" + optimalTeam);
    System.out.println("• Total skill level for a team of two is: "+ optimalSkill);    
    System.out.println("• Skill Difference (broad skill set): (" + higherSkill + " - " + lowerSkill + " = " + (higherSkill - lowerSkill) + ")"); 
long endTime = System.currentTimeMillis();  
long executionTime = endTime - startTime;
System.out.println("\nExecution time: " + executionTime + " milliseconds.");
    }
public static int findIndexByName(String name) { // this method is for after finding the optimal team is to extact the name of each member
    for (int i = 1; i < EmployeeList.length; i++) {
        if (EmployeeList[i] != null && EmployeeList[i].name.equals(name)) {
            return i;
        }}
    return -1; // if not found
}

public static void main(String[] args) throws FileNotFoundException { 

readEmployees();
dynamicProgramming();

}}


/*
// brute force algorithm
public static void bruteForce() {

// Start time
long startTime = System.currentTimeMillis();
    
    
double maxSkill = 0; 
String optimalTeam = ""; 
int skillDifference = 0;
int higherSkill = 0;
int lowerSkill = 0 ;

// the maximum number of members in each team is 2
// the constraint that no employee is part of the same team as their immediate superior.
System.out.println("Brute force: Two-member teams that adhere to the supervisor constraint:"); 

 // the begin of the algorithm
// Iterate over all possible pairs of employees 
//it guarantee that no teams is exceeding the maximum number of members (which is 2 in our case)
for (int i = 1; i < EmployeeList.length; i++) {
for (int j = i + 1; j < EmployeeList.length; j++) {
    
// Check supervisor constraint: i cannot be the supervisor of j, and j cannot be the supervisor of i
if (!isSupervisor(i, j) && !isSupervisor(j, i)) { 
int totalSkill = EmployeeList[i].skillLevel + EmployeeList[j].skillLevel;
System.out.println( "• " + EmployeeList[i].name + " , " + EmployeeList[j].name + " : Skill Level = " + 
        EmployeeList[i].skillLevel + " + " + EmployeeList[j].skillLevel + " = " + totalSkill );

// Check if this is the best team so far 

if (totalSkill > maxSkill) {
maxSkill = totalSkill;
optimalTeam = EmployeeList[i].name + ", " + EmployeeList[j].name;
higherSkill = (int) Math.max(EmployeeList[i].skillLevel, EmployeeList[j].skillLevel);
lowerSkill = (int) Math.min(EmployeeList[i].skillLevel, EmployeeList[j].skillLevel);
skillDifference = higherSkill - lowerSkill ;
} 
}
}// end for 2
}//end for 1


// end of the algorithm

// Print the optimal team
System.out.println("• Optimal Combination Based on Total Skill Level"); 
System.out.println("• Among the valid combinations: The combination " + optimalTeam + " has the highest total skill level of " + 
        (int) maxSkill + "."); 
System.out.println("\n Output:");
System.out.println("• Optimal Team: " + optimalTeam);
System.out.println("• Total Skill Level: " + (int) maxSkill);
System.out.println("• Skill Difference (broad skill set): (" + higherSkill + " - " + lowerSkill + " = " + skillDifference + ")");


 // End time
    long endTime = System.currentTimeMillis();

    // Calculate and print execution time
long executionTime = endTime - startTime;
System.out.println("\nExecution time: " + executionTime + " milliseconds.");

}
*/


