package datastructures;

import model.VisitRecord;

public class SinglyLinkedList {
    public static class Node {
        private VisitRecord data;
        private Node next;

        public Node(VisitRecord data) {
            this.data = data;
            this.next = null;
        }

        public VisitRecord getData() { return data; }
        public Node getNext() { return next; }
        public void setNext(Node next) { this.next = next; }
    }

    private Node head;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.size = 0;
    }

    // Add new visit at the head (most recent visit first)
    public void addVisit(VisitRecord visit) {
        Node newNode = new Node(visit);
        newNode.setNext(head);
        head = newNode;
        size++;
    }

    // Remove visit by Visit ID
    public boolean removeVisit(String visitId) {
        if (head == null) return false;

        if (head.getData().getVisitId().equalsIgnoreCase(visitId)) {
            head = head.getNext();
            size--;
            return true;
        }

        Node current = head;
        while (current.getNext() != null) {
            if (current.getNext().getData().getVisitId().equalsIgnoreCase(visitId)) {
                current.setNext(current.getNext().getNext());
                size--;
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    // Search visit by Visit ID
    public VisitRecord searchVisit(String visitId) {
        Node current = head;
        while (current != null) {
            if (current.getData().getVisitId().equalsIgnoreCase(visitId)) {
                return current.getData();
            }
            current = current.getNext();
        }
        return null;
    }

    public Node getHead() { return head; }
    public int getSize() { return size; }
    public boolean isEmpty() { return head == null; }

    public String toJSON() {
        StringBuilder sb = new StringBuilder("[");
        Node current = head;
        boolean first = true;
        while (current != null) {
            if (!first) sb.append(",");
            sb.append(current.getData().toJSON());
            first = false;
            current = current.getNext();
        }
        sb.append("]");
        return sb.toString();
    }
}
