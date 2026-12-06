
package campusdispatch;

import java.util.ArrayList;

public class EmergencyHeap {

    private ArrayList<Request> heap;

    public EmergencyHeap() {
        heap = new ArrayList<>();
    }

    private boolean hasHigherPriority(Request first, Request second) {

        if (first.getUrgency() > second.getUrgency()) {
            return true;
        }

        if (first.getUrgency() == second.getUrgency()
                && first.getArrivalNumber() < second.getArrivalNumber()) {
            return true;
        }

        return false;
    }

    public boolean insert(Request request) {

        if (request == null
                || request.getType() != RequestType.EMERGENCY
                || request.getStatus() != RequestStatus.PENDING
                || request.getUrgency() < 1
                || request.getUrgency() > 5) {

            return false;
        }

        heap.add(request);

        siftUp(heap.size() - 1);

        return true;
    }

    private void siftUp(int index) {

        while (index > 0) {

            int parentIndex = (index - 1) / 2;

            Request parent = heap.get(parentIndex);
            Request current = heap.get(index);

            if (!hasHigherPriority(current, parent)) {
                break;
            }

            heap.set(parentIndex, current);
            heap.set(index, parent);

            index = parentIndex;
        }
    }

    public Request poll() {

        if (heap.isEmpty()) {
            return null;
        }

        Request highestPriority = heap.get(0);

        Request last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {

            heap.set(0, last);

            siftDown(0);
        }

        return highestPriority;
    }

    private void siftDown(int index) {

        while (2 * index + 1 < heap.size()) {

            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;

            int higherPriorityChild = leftChild;

            if (rightChild < heap.size()
                    && hasHigherPriority(
                            heap.get(rightChild),
                            heap.get(leftChild))) {

                higherPriorityChild = rightChild;
            }

            if (!hasHigherPriority(
                    heap.get(higherPriorityChild),
                    heap.get(index))) {

                break;
            }

            Request temp = heap.get(index);

            heap.set(index, heap.get(higherPriorityChild));

            heap.set(higherPriorityChild, temp);

            index = higherPriorityChild;
        }
    }

    public Request peek() {

        if (heap.isEmpty()) {
            return null;
        }

        return heap.get(0);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    public void displayHeap() {

        if (heap.isEmpty()) {
            System.out.println("Emergency heap is empty.");
            return;
        }
        System.out.println("=====================================================================");

        for (Request request : heap) {
            System.out.println(request + "\n");
        }
        
        System.out.println("=====================================================================");
    }
    
    public boolean removeById(String requestId) {

        if (requestId == null) {
            return false;
        }

        int index = -1;

  
        for (int i = 0; i < heap.size(); i++) {

            if (heap.get(i).getRequestId().equals(requestId)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            return false;
        }

        int lastIndex = heap.size() - 1;

        if (index == lastIndex) {
            heap.remove(lastIndex);
            return true;
        }

        // Replacing the removed element with the last element
        Request lastRequest = heap.remove(lastIndex);

        heap.set(index, lastRequest);

        // Restoring the heap property
        int parentIndex = (index - 1) / 2;

        if (index > 0
                && hasHigherPriority(heap.get(index), heap.get(parentIndex))) {

            siftUp(index);
        }else {
            siftDown(index);
        }

        return true;
    }
}
