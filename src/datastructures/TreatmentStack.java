package datastructures;

import model.TreatmentRecord;
import java.util.ArrayList;
import java.util.List;

public class TreatmentStack {

    public static class StackNode {
        private TreatmentRecord record;
        private StackNode next;

        public StackNode(TreatmentRecord record) {
            this.record = record;
            this.next = null;
        }

        public TreatmentRecord getRecord() { return record; }
        public StackNode getNext() { return next; }
        public void setNext(StackNode next) { this.next = next; }
    }

    private StackNode top;
    private int size;

    public TreatmentStack() {
        this.top = null;
        this.size = 0;
    }

    // 1. Push - Add completed treatment record to top of stack (LIFO)
    public void push(TreatmentRecord record) {
        if (record == null) return;
        StackNode newNode = new StackNode(record);
        newNode.setNext(top);
        top = newNode;
        size++;
    }

    // 2. Pop - Remove most recently completed treatment record from top of stack
    public TreatmentRecord pop() {
        if (isEmpty()) {
            return null; // Empty stack handling
        }
        TreatmentRecord record = top.getRecord();
        top = top.getNext();
        size--;
        return record;
    }

    // Peek top record
    public TreatmentRecord peek() {
        if (isEmpty()) return null;
        return top.getRecord();
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }

    public StackNode getTop() {
        return top;
    }

    public List<TreatmentRecord> toList() {
        List<TreatmentRecord> list = new ArrayList<>();
        StackNode current = top;
        while (current != null) {
            list.add(current.getRecord());
            current = current.getNext();
        }
        return list;
    }

    public String toJSON() {
        StringBuilder sb = new StringBuilder("[");
        StackNode current = top;
        boolean first = true;
        while (current != null) {
            if (!first) sb.append(",");
            sb.append(current.getRecord().toJSON());
            first = false;
            current = current.getNext();
        }
        sb.append("]");
        return sb.toString();
    }
}
