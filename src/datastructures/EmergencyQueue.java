package datastructures;

import model.Patient;
import java.util.ArrayList;
import java.util.List;

public class EmergencyQueue {

    public static class QueueNode {
        private Patient patient;
        private QueueNode next;

        public QueueNode(Patient patient) {
            this.patient = patient;
            this.next = null;
        }

        public Patient getPatient() { return patient; }
        public QueueNode getNext() { return next; }
        public void setNext(QueueNode next) { this.next = next; }
    }

    private QueueNode front;
    private QueueNode rear;
    private int size;

    public EmergencyQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    // 1. Enqueue - Add patient to emergency waiting queue (FIFO)
    public void enqueue(Patient patient) {
        if (patient == null) return;
        QueueNode newNode = new QueueNode(patient);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.setNext(newNode);
            rear = newNode;
        }
        size++;
    }

    // 2. Dequeue - Remove next patient for emergency treatment
    public Patient dequeue() {
        if (isEmpty()) {
            return null; // Queue empty handling
        }
        Patient patient = front.getPatient();
        front = front.getNext();
        if (front == null) {
            rear = null;
        }
        size--;
        return patient;
    }

    // Peek next patient without removing
    public Patient peek() {
        if (isEmpty()) return null;
        return front.getPatient();
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int getSize() {
        return size;
    }

    public QueueNode getFront() {
        return front;
    }

    public List<Patient> toList() {
        List<Patient> list = new ArrayList<>();
        QueueNode current = front;
        while (current != null) {
            list.add(current.getPatient());
            current = current.getNext();
        }
        return list;
    }

    public String toJSON() {
        StringBuilder sb = new StringBuilder("[");
        QueueNode current = front;
        boolean first = true;
        while (current != null) {
            if (!first) sb.append(",");
            sb.append(current.getPatient().toJSON());
            first = false;
            current = current.getNext();
        }
        sb.append("]");
        return sb.toString();
    }
}
