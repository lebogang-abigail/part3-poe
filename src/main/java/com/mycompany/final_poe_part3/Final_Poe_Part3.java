/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

              package com.mycompany.final_poe_part3;

/**
 * Final POE Part 3 
 * @author Student
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.Random;
import java.io.*;

public class Final_Poe_Part3 {
    
    private boolean isLoggedIn = false;
    private static int globalMessageCounter = 0;
    
    // Arrays
    private List<Message> sentMessages;        //  all the messages sent
    private List<Message> disregardedMessages;  // all the messages that were disregarded
    private List<Message> storedMessages;       // stored messages
    private List<String> messageHashes;         //  all the message hashes
    private List<Long> messageIDs;              //  all the message IDs
    
    // Message class
    static class Message implements Serializable {
        private static final long serialVersionUID = 1L;
        private long uniqueMessageID;
        private int messageNumber;
        private String recipient;
        private String content;
        private String sender;
        private String timestamp;
        private String messageHash;
        private boolean isSent;
        private boolean isStored;
        private boolean isDisregarded;
        
        public Message(String content, String sender, String recipient) {
            this.uniqueMessageID = generateUniqueID();
            this.messageNumber = ++globalMessageCounter;
            this.content = content;
            this.sender = sender;
            this.recipient = recipient;
            this.timestamp = java.time.LocalDateTime.now().toString();
            this.messageHash = generateMessageHash();
            this.isSent = false;
            this.isStored = false;
            this.isDisregarded = false;
        }
        
        private long generateUniqueID() {
            Random random = new Random();
            return 1_000_000_000L + (long)(random.nextDouble() * 9_000_000_000L);
        }
        
        private String generateMessageHash() {
            String idStr = String.valueOf(uniqueMessageID);
            String firstTwoDigits = idStr.substring(0, 2);
            String[] words = content.trim().split("\\s+");
            String firstWord = words.length > 0 ? words[0] : "";
            String lastWord = words.length > 0 ? words[words.length - 1] : "";
            String combinedWords = (firstWord + lastWord).toUpperCase();
            return firstTwoDigits + ":" + messageNumber + ":" + combinedWords;
        }
        
        public static boolean isValidMessageLength(String message) {
            return message.length() <= 250;
        }
        
        public static boolean isValidRecipient(String cellphone) {
            String internationalPhoneRegex = "^\\+[0-9]{1,3}[0-9]{8,9}$";
            return Pattern.matches(internationalPhoneRegex, cellphone) && cellphone.length() <= 13;
        }
        
        // Getters
        public long getUniqueMessageID() { return uniqueMessageID; }
        public int getMessageNumber() { return messageNumber; }
        public String getRecipient() { return recipient; }
        public String getContent() { return content; }
        public String getSender() { return sender; }
        public String getTimestamp() { return timestamp; }
        public String getMessageHash() { return messageHash; }
        public boolean isSent() { return isSent; }
        public boolean isStored() { return isStored; }
        public boolean isDisregarded() { return isDisregarded; }
        
        // Setters
        public void setSent(boolean sent) { isSent = sent; }
        public void setStored(boolean stored) { isStored = stored; }
        public void setDisregarded(boolean disregarded) { isDisregarded = disregarded; }
        
        //  file storage
        public String toFileString() {
            StringBuilder sb = new StringBuilder();
            sb.append(uniqueMessageID).append("|");
            sb.append(messageNumber).append("|");
            sb.append(recipient).append("|");
            sb.append(content).append("|");
            sb.append(sender).append("|");
            sb.append(timestamp).append("|");
            sb.append(messageHash).append("|");
            sb.append(isSent).append("|");
            sb.append(isStored).append("|");
            sb.append(isDisregarded);
            return sb.toString();
        }
        
        //  file string
        public static Message fromFileString(String line) {
            String[] parts = line.split("\\|");
            if (parts.length >= 10) {
                Message msg = new Message(parts[4], parts[3], parts[2]);
                msg.uniqueMessageID = Long.parseLong(parts[0]);
                msg.messageNumber = Integer.parseInt(parts[1]);
                msg.timestamp = parts[5];
                msg.messageHash = parts[6];
                msg.isSent = Boolean.parseBoolean(parts[7]);
                msg.isStored = Boolean.parseBoolean(parts[8]);
                msg.isDisregarded = Boolean.parseBoolean(parts[9]);
                return msg;
            }
            return null;
        }
        
        @Override
        public String toString() {
            String status = "";
            if (isSent) status = " [SENT]";
            if (isStored) status = " [STORED]";
            if (isDisregarded) status = " [DISREGARDED]";
            
            return "╔══════════════════════════════════════════════════════════════╗\n" +
                   "║ Message #" + String.format("%-60s", messageNumber + status) + "║\n" +
                   "╠══════════════════════════════════════════════════════════════╣\n" +
                   "║ ID: " + uniqueMessageID + "\n" +
                   "║ Hash: " + messageHash + "\n" +
                   "║ From: " + sender + "\n" +
                   "║ To: " + recipient + "\n" +
                   "║ Time: " + timestamp + "\n" +
                   "║ Content: " + content + "\n" +
                   "╚══════════════════════════════════════════════════════════════╝";
        }
    }
    
    // User class
    static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String username;
        String password;
        String cellphoneNumber;
        String firstName;
        String lastName;
        
        public User(String username, String password, String cellphoneNumber) {
            this.username = username;
            this.password = password;
            this.cellphoneNumber = cellphoneNumber;
        }
        
        public User(String username, String password, String cellphoneNumber, String firstName, String lastName) {
            this.username = username;
            this.password = password;
            this.cellphoneNumber = cellphoneNumber;
            this.firstName = firstName;
            this.lastName = lastName;
        }
        
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getCellphoneNumber() { return cellphoneNumber; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        
        public void setPassword(String password) { this.password = password; }
        
        @Override
        public String toString() {
            return "User: " + username + " | Name: " + firstName + " " + lastName + " | Phone: " + cellphoneNumber;
        }
    }
    
    private List<User> users;
    private Scanner scanner;
    private User currentLoggedInUser;
    
    public Final_Poe_Part3() {
        users = new ArrayList<>();
        
        // Initialize the required arrays
        sentMessages = new ArrayList<>();
        disregardedMessages = new ArrayList<>();
        storedMessages = new ArrayList<>();
        messageHashes = new ArrayList<>();
        messageIDs = new ArrayList<>();
        
        scanner = new Scanner(System.in);
        currentLoggedInUser = null;
        isLoggedIn = false;
        
        loadStoredMessagesFromFile();
    }
    
    // file handling 
    
    private void saveStoredMessagesToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("stored_messages.txt"))) {
            for (Message msg : storedMessages) {
                writer.println(msg.toFileString());
            }
            System.out.println("Stored messages saved to stored_messages.txt");
        } catch (IOException e) {
            System.out.println("Error saving stored messages: " + e.getMessage());
        }
    }
    
    private void loadStoredMessagesFromFile() {
        File file = new File("stored_messages.txt");
        if (!file.exists()) {
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Message msg = Message.fromFileString(line);
                if (msg != null) {
                    storedMessages.add(msg);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading stored messages: " + e.getMessage());
        }
    }
    
    //  stored messages
    
    // sender and recipient of all stored messages
    public void displayStoredMessagesSenderRecipient() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           STORED MESSAGES - SENDER & RECIPIENT              ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (storedMessages.isEmpty()) {
            System.out.println("║                    NO STORED MESSAGES                       ║");
        } else {
            for (int i = 0; i < storedMessages.size(); i++) {
                Message msg = storedMessages.get(i);
                System.out.println("║ [" + (i+1) + "] Sender: " + String.format("%-30s", msg.getSender()) + "║");
                System.out.println("║     Recipient: " + String.format("%-28s", msg.getRecipient()) + "║");
                if (i < storedMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    //   longest stored message
    public void displayLongestStoredMessage() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                 LONGEST STORED MESSAGE                       ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (storedMessages.isEmpty()) {
            System.out.println("║                    NO STORED MESSAGES                       ║");
        } else {
            Message longestMessage = storedMessages.get(0);
            for (Message msg : storedMessages) {
                if (msg.getContent().length() > longestMessage.getContent().length()) {
                    longestMessage = msg;
                }
            }
            System.out.println("║ Message ID: " + longestMessage.getUniqueMessageID());
            System.out.println("║ Message Hash: " + longestMessage.getMessageHash());
            System.out.println("║ From: " + longestMessage.getSender());
            System.out.println("║ To: " + longestMessage.getRecipient());
            System.out.println("║ Length: " + longestMessage.getContent().length() + " characters");
            System.out.println("║ Content: " + longestMessage.getContent());
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    //   message ID and displaying the correct recipient and message
    public void searchMessageByID() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              SEARCH MESSAGE BY ID                            ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages available.");
            return;
        }
        
        System.out.print("Enter Message ID to search: ");
        long searchID;
        try {
            searchID = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
            return;
        }
        
        boolean found = false;
        for (Message msg : storedMessages) {
            if (msg.getUniqueMessageID() == searchID) {
                System.out.println("MESSAGE FOUND!");
                System.out.println("Recipient: " + msg.getRecipient());
                System.out.println("Message: " + msg.getContent());
                System.out.println("Sender: " + msg.getSender());
                System.out.println("Timestamp: " + msg.getTimestamp());
                found = true;
                break;
            }
        }
        
        if (!found) {
            System.out.println(" No message found with ID: " + searchID);
        }
    }
    
    //   messages stored for a particular recipient
    public void searchMessagesByRecipient() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           SEARCH MESSAGES BY RECIPIENT                       ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages available.");
            return;
        }
        
        System.out.print("Enter recipient cell number to search: ");
        String recipient = scanner.nextLine();
        
        List<Message> foundMessages = new ArrayList<>();
        for (Message msg : storedMessages) {
            if (msg.getRecipient().equals(recipient)) {
                foundMessages.add(msg);
            }
        }
        
        if (foundMessages.isEmpty()) {
            System.out.println(" No messages found for recipient: " + recipient);
        } else {
            System.out.println(" Found " + foundMessages.size() + " message(s) for " + recipient);
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            for (int i = 0; i < foundMessages.size(); i++) {
                Message msg = foundMessages.get(i);
                System.out.println("║ Message " + (i+1) + ":");
                System.out.println("║   ID: " + msg.getUniqueMessageID());
                System.out.println("║   Hash: " + msg.getMessageHash());
                System.out.println("║   From: " + msg.getSender());
                System.out.println("║   Content: " + (msg.getContent().length() > 50 ? 
                    msg.getContent().substring(0, 47) + "..." : msg.getContent()));
                if (i < foundMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
        }
    }
    
    // Feature e: Delete a message using the message hash
    public void deleteMessageByHash() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              DELETE MESSAGE BY HASH                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages available.");
            return;
        }
        
        System.out.println("Available Stored Messages:");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        for (int i = 0; i < storedMessages.size(); i++) {
            Message msg = storedMessages.get(i);
            System.out.println("║ [" + (i+1) + "] Hash: " + msg.getMessageHash());
            System.out.println("║     ID: " + msg.getUniqueMessageID());
            System.out.println("║     To: " + msg.getRecipient());
            if (i < storedMessages.size() - 1) {
                System.out.println("║──────────────────────────────────────────────────────────║");
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        System.out.print("Enter Message Hash to delete: ");
        String hashToDelete = scanner.nextLine();
        
        boolean found = false;
        for (int i = 0; i < storedMessages.size(); i++) {
            if (storedMessages.get(i).getMessageHash().equals(hashToDelete)) {
                Message deletedMsg = storedMessages.remove(i);
                System.out.println(" MESSAGE SUCCESSFULLY DELETED!");
                System.out.println("  Deleted Message ID: " + deletedMsg.getUniqueMessageID());
                System.out.println("  Deleted Message Hash: " + deletedMsg.getMessageHash());
                saveStoredMessagesToFile();
                found = true;
                break;
            }
        }
        
        if (!found) {
            System.out.println(" No message found with hash: " + hashToDelete);
        }
    }
    
    // Feature f: Display a report that lists the full details of all stored messages
    public void displayStoredMessagesReport() {
        System.out.println("╔════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                         STORED MESSAGES FULL REPORT                          ║");
        System.out.println("╠════════════════════════════════════════════════════════════════════════════════╣");
        System.out.println("║ Total Stored Messages: " + String.format("%-60d", storedMessages.size()) + "║");
        System.out.println("╠════════════════════════════════════════════════════════════════════════════════╣");
        
        if (storedMessages.isEmpty()) {
            System.out.println("║                         NO STORED MESSAGES                                  ║");
        } else {
            for (int i = 0; i < storedMessages.size(); i++) {
                Message msg = storedMessages.get(i);
                System.out.println("║ MESSAGE #" + (i+1));
                System.out.println("║ ┌────────────────────────────────────────────────────────────────────┐");
                System.out.println("║ │ Message ID:      " + msg.getUniqueMessageID());
                System.out.println("║ │ Message Number:  " + msg.getMessageNumber());
                System.out.println("║ │ Message Hash:    " + msg.getMessageHash());
                System.out.println("║ │ Sender:          " + msg.getSender());
                System.out.println("║ │ Recipient:       " + msg.getRecipient());
                System.out.println("║ │ Timestamp:       " + msg.getTimestamp());
                System.out.println("║ │ Content Length:  " + msg.getContent().length() + " characters");
                System.out.println("║ │ Content:         " + msg.getContent());
                System.out.println("║ └────────────────────────────────────────────────────────────────────┘");
                if (i < storedMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚════════════════════════════════════════════════════════════════════════════════╝");
    }
    
    // Stored Messages Main Menu
    public void storedMessagesMenu() {
        while (true) {
            System.out.println("╔════════════════════════════════════════════════════════════════════════════╗");
            System.out.println("║                         STORED MESSAGES MENU                               ║");
            System.out.println("╠════════════════════════════════════════════════════════════════════════════╣");
            System.out.println("║  a) Display sender and recipient of all stored messages                    ║");
            System.out.println("║  b) Display the longest stored message                                     ║");
            System.out.println("║  c) Search for a message ID and display recipient and message              ║");
            System.out.println("║  d) Search for all messages for a particular recipient                     ║");
            System.out.println("║  e) Delete a message using the message hash                                ║");
            System.out.println("║  f) Display full report of all stored messages                             ║");
            System.out.println("║  g) Return to QuickChat Menu                                               ║");
            System.out.println("╚════════════════════════════════════════════════════════════════════════════╝");
            System.out.print("Choose option (a-g): ");
            
            String choice = scanner.nextLine().toLowerCase();
            
            switch (choice) {
                case "a":
                    displayStoredMessagesSenderRecipient();
                    break;
                case "b":
                    displayLongestStoredMessage();
                    break;
                case "c":
                    searchMessageByID();
                    break;
                case "d":
                    searchMessagesByRecipient();
                    break;
                case "e":
                    deleteMessageByHash();
                    break;
                case "f":
                    displayStoredMessagesReport();
                    break;
                case "g":
                    System.out.println("Returning to QuickChat Menu...");
                    return;
                default:
                    System.out.println("Invalid option. Please choose a-g.");
            }
            
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }
    
    // array display
    
    public void displaySentMessagesArray() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    SENT MESSAGES ARRAY                       ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (sentMessages.isEmpty()) {
            System.out.println("║                    [ARRAY IS EMPTY]                         ║");
        } else {
            System.out.println("║ Total Messages: " + String.format("%-60d", sentMessages.size()) + "║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            for (int i = 0; i < sentMessages.size(); i++) {
                Message msg = sentMessages.get(i);
                System.out.println("║ [" + (i+1) + "] ID: " + msg.getUniqueMessageID());
                System.out.println("║     Hash: " + msg.getMessageHash());
                System.out.println("║     To: " + msg.getRecipient());
                if (i < sentMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    public void displayDisregardedMessagesArray() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                 DISREGARDED MESSAGES ARRAY                   ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (disregardedMessages.isEmpty()) {
            System.out.println("║                    [ARRAY IS EMPTY]                         ║");
        } else {
            System.out.println("║ Total Disregarded: " + String.format("%-57d", disregardedMessages.size()) + "║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            for (int i = 0; i < disregardedMessages.size(); i++) {
                Message msg = disregardedMessages.get(i);
                System.out.println("║ [" + (i+1) + "] ID: " + msg.getUniqueMessageID());
                System.out.println("║     Hash: " + msg.getMessageHash());
                if (i < disregardedMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    public void displayStoredMessagesArray() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           STORED MESSAGES ARRAY (FROM FILE)                 ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (storedMessages.isEmpty()) {
            System.out.println("║                    [ARRAY IS EMPTY]                         ║");
        } else {
            System.out.println("║ Total Stored: " + String.format("%-61d", storedMessages.size()) + "║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            for (int i = 0; i < storedMessages.size(); i++) {
                Message msg = storedMessages.get(i);
                System.out.println("║ [" + (i+1) + "] ID: " + msg.getUniqueMessageID());
                System.out.println("║     Hash: " + msg.getMessageHash());
                System.out.println("║     To: " + msg.getRecipient());
                System.out.println("║     From: " + msg.getSender());
                if (i < storedMessages.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    public void displayMessageHashesArray() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   MESSAGE HASHES ARRAY                       ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (messageHashes.isEmpty()) {
            System.out.println("║                    [ARRAY IS EMPTY]                         ║");
        } else {
            System.out.println("║ Total Hashes: " + String.format("%-61d", messageHashes.size()) + "║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            for (int i = 0; i < messageHashes.size(); i++) {
                System.out.println("║ [" + (i+1) + "] " + messageHashes.get(i));
                if (i < messageHashes.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    public void displayMessageIDsArray() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    MESSAGE IDS ARRAY                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        
        if (messageIDs.isEmpty()) {
            System.out.println("║                    [ARRAY IS EMPTY]                         ║");
        } else {
            System.out.println("║ Total IDs: " + String.format("%-63d", messageIDs.size()) + "║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            for (int i = 0; i < messageIDs.size(); i++) {
                System.out.println("║ [" + (i+1) + "] " + messageIDs.get(i));
                if (i < messageIDs.size() - 1) {
                    System.out.println("║──────────────────────────────────────────────────────────║");
                }
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
    
    public void displayAllArrays() {
        System.out.println("╔═══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                          ALL MESSAGE ARRAYS                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════╝");
        
        displaySentMessagesArray();
        displayDisregardedMessagesArray();
        displayStoredMessagesArray();
        displayMessageHashesArray();
        displayMessageIDsArray();
    }
    
    public void viewIndividualArraysMenu() {
        while (true) {
            System.out.println("╔════════════════════════════════════════════════════════╗");
            System.out.println("║                 SELECT ARRAY TO VIEW                   ║");
            System.out.println("╠════════════════════════════════════════════════════════╣");
            System.out.println("║  1) Sent Messages Array                                ║");
            System.out.println("║  2) Disregarded Messages Array                         ║");
            System.out.println("║  3) Stored Messages Array                              ║");
            System.out.println("║  4) Message Hashes Array                               ║");
            System.out.println("║  5) Message IDs Array                                  ║");
            System.out.println("║  6) Return to Main Menu                                ║");
            System.out.println("╚════════════════════════════════════════════════════════╝");
            System.out.print("Choose option (1-6): ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    displaySentMessagesArray();
                    break;
                case "2":
                    displayDisregardedMessagesArray();
                    break;
                case "3":
                    displayStoredMessagesArray();
                    break;
                case "4":
                    displayMessageHashesArray();
                    break;
                case "5":
                    displayMessageIDsArray();
                    break;
                case "6":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
            
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }
    
    //validation
    
    private boolean isValidUsername(String username) {
        return username.contains("_") && username.length() <= 5;
    }
    
    private boolean isValidCellphoneNumber(String cellphone) {
        String saPhoneRegex = "^(\\+27|0)[6-8][0-9]{8}$";
        return Pattern.matches(saPhoneRegex, cellphone);
    }
    
    private boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        return Pattern.matches(passwordRegex, password);
    }
    
    //user regisration
    
    public void register() {
        System.out.println("=== User Registration ===");
        
        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();
        
        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();
        
        System.out.print("Enter username (must contain underscore and be ≤ 5 characters): ");
        String username = scanner.nextLine();
        
        if (isValidUsername(username)) {
            System.out.println("Username successfully captured.");
        } else {
            System.out.println("Username is not correctly formatted");
            return;
        }
        
        System.out.print("Enter password (min 8 chars, at least 1 uppercase, 1 lowercase, 1 digit, 1 special character): ");
        String password = scanner.nextLine();
        if (isValidPassword(password)) {
            System.out.println("Password successfully captured.");
        } else {
            System.out.println("Password is not correctly formatted");
            return;
        }
        
        System.out.print("Enter South African cellphone number: ");
        String cellphone = scanner.nextLine();
        
        if (isValidCellphoneNumber(cellphone)) {
            System.out.println("Cellphone number successfully captured.");
        } else {
            System.out.println("Cellphone number is incorrectly formatted.");
            return;
        }
        
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                System.out.println("Username already exists.");
                return;
            }
        }
        
        User newUser = new User(username, password, cellphone, firstName, lastName);
        users.add(newUser);
        System.out.println("Registration successful!");
        System.out.println("Welcome " + firstName + " " + lastName + " (" + username + ")!");
    }
    
    // user login
    
    public void login() {
        System.out.println("=== User Login ===");
        
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        Login loginSystem = new Login(users);
        
        boolean status = loginSystem.loginUser(username, password);
        
        System.out.println(loginSystem.returnLoginStatus(status, username));
        
        if (status) {
            isLoggedIn = true;
            for (User user : users) {
                if (user.getUsername().equals(username)) {
                    currentLoggedInUser = user;
                    break;
                }
            }
        } else {
            isLoggedIn = false;
            currentLoggedInUser = null;
        }
    }
    
    // send messages 
    
    public void sendMessages() {
        System.out.print("How many messages would you like to create? ");
        int numMessages = 0;
        
        while (true) {
            try {
                numMessages = Integer.parseInt(scanner.nextLine());
                if (numMessages > 0) {
                    break;
                } else {
                    System.out.print("Please enter a positive number: ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
            }
        }
        
        System.out.println("You can now create " + numMessages + " message(s):");
        
        for (int i = 1; i <= numMessages; i++) {
            System.out.println("--- Message " + i + " ---");
            
            System.out.print("Enter recipient's cell number (with international code, e.g., +27712345678): ");
            String recipient = scanner.nextLine();
            
            while (!Message.isValidRecipient(recipient)) {
                System.out.println("Invalid recipient number.");
                System.out.print("Enter recipient's cell number again: ");
                recipient = scanner.nextLine();
            }
            
            String messageContent = "";
            boolean validMessage = false;
            
            while (!validMessage) {
                System.out.print("Enter your message (max 250 characters): ");
                messageContent = scanner.nextLine();
                
                if (Message.isValidMessageLength(messageContent)) {
                    System.out.println(" Message length valid");
                    validMessage = true;
                } else {
                    System.out.println("Message too long. Current length: " + messageContent.length());
                }
            }
            
            String senderName = currentLoggedInUser.getFirstName() + " " + currentLoggedInUser.getLastName();
            Message message = new Message(messageContent, senderName, recipient);
            
            boolean actionChosen = false;
            while (!actionChosen) {
                System.out.println("What would you like to do with this message?");
                System.out.println("1) Send Message");
                System.out.println("2) Disregard Message (Delete)");
                System.out.println("3) Store Message to send later");
                System.out.print("Choose option (1-3): ");
                
                String action = scanner.nextLine();
                
                switch (action) {
                    case "1":
                        message.setSent(true);
                        sentMessages.add(message);
                        messageHashes.add(message.getMessageHash());
                        messageIDs.add(message.getUniqueMessageID());
                        System.out.println(" Message successfully sent!");
                        System.out.println("  Message ID: " + message.getUniqueMessageID());
                        System.out.println("  Message Hash: " + message.getMessageHash());
                        actionChosen = true;
                        break;
                        
                    case "2":
                        System.out.println("Press 0 to delete the message");
                        String confirm = scanner.nextLine();
                        if (confirm.equals("0")) {
                            message.setDisregarded(true);
                            disregardedMessages.add(message);
                            System.out.println(" Message discarded and deleted.");
                            actionChosen = true;
                        } else {
                            System.out.println("Deletion cancelled.");
                            actionChosen = true;
                        }
                        break;
                        
                    case "3":
                        message.setStored(true);
                        storedMessages.add(message);
                        saveStoredMessagesToFile();
                        System.out.println(" Message successfully stored!");
                        System.out.println("  Message ID: " + message.getUniqueMessageID());
                        System.out.println("  Message Hash: " + message.getMessageHash());
                        actionChosen = true;
                        break;
                        
                    default:
                        System.out.println("Invalid option.");
                }
            }
        }
        
        System.out.println(" Message creation completed!");
        System.out.println("  - Messages sent: " + sentMessages.size());
        System.out.println("  - Messages stored: " + storedMessages.size());
        System.out.println("  - Messages disregarded: " + disregardedMessages.size());
    }
    
    public void sendStoredMessages() {
        if (storedMessages.isEmpty()) {
            System.out.println("No messages are currently stored.");
            return;
        }
        
        System.out.println("=== Stored Messages ===");
        for (int i = 0; i < storedMessages.size(); i++) {
            System.out.println((i + 1) + ". " + storedMessages.get(i).getMessageHash());
        }
        
        System.out.println("Do you want to send all stored messages?");
        System.out.println("1) Send all stored messages");
        System.out.println("2) Send specific message by ID");
        System.out.println("3) Return to main menu");
        System.out.print("Choose option (1-3): ");
        
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                for (Message message : storedMessages) {
                    message.setSent(true);
                    message.setStored(false);
                    sentMessages.add(message);
                    messageHashes.add(message.getMessageHash());
                    messageIDs.add(message.getUniqueMessageID());
                }
                System.out.println("done " + storedMessages.size() + " message(s) successfully sent!");
                storedMessages.clear();
                saveStoredMessagesToFile();
                break;
                
            case "2":
                System.out.print("Enter Message ID to send: ");
                long messageID;
                try {
                    messageID = Long.parseLong(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid ID format.");
                    return;
                }
                
                boolean found = false;
                for (int i = 0; i < storedMessages.size(); i++) {
                    if (storedMessages.get(i).getUniqueMessageID() == messageID) {
                        Message msg = storedMessages.remove(i);
                        msg.setSent(true);
                        sentMessages.add(msg);
                        messageHashes.add(msg.getMessageHash());
                        messageIDs.add(msg.getUniqueMessageID());
                        System.out.println("Message successfully sent!");
                        found = true;
                        saveStoredMessagesToFile();
                        break;
                    }
                }
                
                if (!found) {
                    System.out.println("Message with ID " + messageID + " not found.");
                }
                break;
                
            case "3":
                System.out.println("Returning to main menu...");
                break;
                
            default:
                System.out.println("Invalid option.");
        }
    }
    
    public void showRecentMessages() {
        if (sentMessages.isEmpty() && storedMessages.isEmpty() && disregardedMessages.isEmpty()) {
            System.out.println("No messages have been created yet.");
            return;
        }
        
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                       MESSAGE SUMMARY                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║ Total Messages Sent: " + String.format("%-54d", sentMessages.size()) + "║");
        System.out.println("║ Total Messages Stored: " + String.format("%-52d", storedMessages.size()) + "║");
        System.out.println("║ Total Messages Disregarded: " + String.format("%-48d", disregardedMessages.size()) + "║");
        System.out.println("║ Total Message Hashes: " + String.format("%-53d", messageHashes.size()) + "║");
        System.out.println("║ Total Message IDs: " + String.format("%-55d", messageIDs.size()) + "║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
        
        if (!sentMessages.isEmpty()) {
            System.out.println("=== SENT MESSAGES ===");
            for (Message message : sentMessages) {
                System.out.println(message.toString());
                System.out.println();
            }
        }
    }
    
    public void retrieveMessageByID() {
        if (messageIDs.isEmpty()) {
            System.out.println("No messages have been created yet.");
            return;
        }
        
        System.out.print("Enter Message ID to retrieve: ");
        long messageID;
        
        try {
            messageID = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
            return;
        }
        
        boolean found = false;
        
        for (Message message : sentMessages) {
            if (message.getUniqueMessageID() == messageID) {
                System.out.println("=== Message Found (SENT) ===");
                System.out.println(message.toString());
                found = true;
                break;
            }
        }
        
        if (!found) {
            for (Message message : storedMessages) {
                if (message.getUniqueMessageID() == messageID) {
                    System.out.println("=== Message Found (STORED) ===");
                    System.out.println(message.toString());
                    found = true;
                    break;
                }
            }
        }
        
        if (!found) {
            System.out.println("Message with ID " + messageID + " not found.");
        }
    }
    
    public void deleteMessageByID() {
        if (messageIDs.isEmpty()) {
            System.out.println("No messages have been created yet.");
            return;
        }
        
        System.out.print("Enter Message ID to delete: ");
        long messageID;
        
        try {
            messageID = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
            return;
        }
        
        boolean found = false;
        
        for (int i = 0; i < sentMessages.size(); i++) {
            if (sentMessages.get(i).getUniqueMessageID() == messageID) {
                sentMessages.remove(i);
                messageHashes.remove(i);
                messageIDs.remove(i);
                System.out.println(" Message deleted from SENT MESSAGES!");
                found = true;
                break;
            }
        }
        
        if (!found) {
            for (int i = 0; i < storedMessages.size(); i++) {
                if (storedMessages.get(i).getUniqueMessageID() == messageID) {
                    storedMessages.remove(i);
                    System.out.println(" Message deleted from STORED MESSAGES!");
                    saveStoredMessagesToFile();
                    found = true;
                    break;
                }
            }
        }
        
        if (!found) {
            for (int i = 0; i < disregardedMessages.size(); i++) {
                if (disregardedMessages.get(i).getUniqueMessageID() == messageID) {
                    disregardedMessages.remove(i);
                    System.out.println(" Message deleted from DISREGARDED MESSAGES!");
                    found = true;
                    break;
                }
            }
        }
        
        if (!found) {
            System.out.println("Message with ID " + messageID + " not found.");
        }
    }
    
    public void changePassword() {
        System.out.println("=== Change Password ===");
        
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter current password: ");
        String currentPassword = scanner.nextLine();
        
        boolean found = false;
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(currentPassword)) {
                found = true;
                System.out.print("Enter new password: ");
                String newPassword = scanner.nextLine();
                
                if (isValidPassword(newPassword)) {
                    user.setPassword(newPassword);
                    System.out.println("Password changed successfully!");
                } else {
                    System.out.println("Password does not meet security requirements.");
                }
                break;
            }
        }
        
        if (!found) {
            System.out.println("Invalid username or password.");
        }
    }
    
    public void viewAllUsers() {
        System.out.println("=== Registered Users ===");
        if (users.isEmpty()) {
            System.out.println("No users registered yet.");
        } else {
            for (int i = 0; i < users.size(); i++) {
                System.out.println((i + 1) + ". " + users.get(i).toString());
            }
        }
    }
    
    public void checkUsernameAvailability() {
        System.out.print("Enter username to check: ");
        String username = scanner.nextLine();
        
        if (!isValidUsername(username)) {
            System.out.println("Username format is invalid.");
            return;
        }
        
        boolean found = false;
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                System.out.println("Username is already taken.");
                found = true;
                break;
            }
        }
        
        if (!found) {
            System.out.println("Username is available!");
        }
    }
    
    public void displayMenu() {
        System.out.println("=== User Authentication System ===");
        System.out.println("1. Register New Account");
        System.out.println("2. Login");
        System.out.println("3. Change Password");
        System.out.println("4. Check Username Availability");
        System.out.println("5. View All Users");
        System.out.println("6. Exit");
        System.out.print("Choose an option (1-6): ");
    }
    
    // ==================== QUICK CHAT MENU ====================
    
    public void quickChatMenu() {
        if (!isLoggedIn || currentLoggedInUser == null) {
            System.out.println("You must log in first.");
            return;
        }
        
        System.out.println("\nWelcome to QuickChat, " + currentLoggedInUser.getFirstName() + "!");
        
        while (true) {
            System.out.println("\n╔════════════════════════════════════════════════════════╗");
            System.out.println("║                    QUICKCHAT MENU                      ║");
            System.out.println("╠════════════════════════════════════════════════════════╣");
            System.out.println("║  1) Send Messages                                      ║");
            System.out.println("║  2) Show recently sent messages                        ║");
            System.out.println("║  3) Retrieve message by ID                             ║");
            System.out.println("║  4) Delete message by ID                               ║");
            System.out.println("║  5) Send stored messages                               ║");
            System.out.println("║  6) Stored Messages Management                         ║");
            System.out.println("║  7) Display ALL Arrays                                 ║");
            System.out.println("║  8) View Individual Arrays                             ║");
            System.out.println("║  9) Quit                                               ║");
            System.out.println("╚════════════════════════════════════════════════════════╝");
            System.out.print("Choose option (1-9): ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    sendMessages();
                    break;
                case "2":
                    showRecentMessages();
                    break;
                case "3":
                    retrieveMessageByID();
                    break;
                case "4":
                    deleteMessageByID();
                    break;
                case "5":
                    sendStoredMessages();
                    break;
                case "6":
                    storedMessagesMenu();
                    break;
                case "7":
                    displayAllArrays();
                    break;
                case "8":
                    viewIndividualArraysMenu();
                    break;
                case "9":
                    System.out.println("Exiting QuickChat...");
                    isLoggedIn = false;
                    currentLoggedInUser = null;
                    return;
                default:
                    System.out.println("Invalid option.");
            }
            
            if (!choice.equals("9")) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
    }
    
    // ==================== MAIN RUN METHOD ====================
    
    public void run() {
        while (true) {
            displayMenu();
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    register();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "2":
                    login();
                    if (isLoggedIn) {
                        quickChatMenu();
                    }
                    if (!isLoggedIn) {
                        System.out.println("\nPress Enter to continue...");
                        scanner.nextLine();
                    }
                    break;
                case "3":
                    changePassword();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "4":
                    checkUsernameAvailability();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "5":
                    viewAllUsers();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "6":
                    System.out.println("Thank you for using the system. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-6.");
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
            }
        }
    }
    
    public static void main(String[] args) {
        Final_Poe_Part3 system = new Final_Poe_Part3();
        system.run();
    }
}