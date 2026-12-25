package org.ajls.lib.collection;

import java.util.Arrays;

public class HandleStore<T> {
    //todo 加一个遍历句柄和数据的功能 https://chat.deepseek.com/a/chat/s/002063fd-cd6d-450c-a775-aaa8477996c3
    private Object[] data;
    private boolean[] free; // true 表示该位置空闲
    private int[] nextFree; // 空闲链表
    private int freeHead = -1;
    private int size = 0;

    public HandleStore(int initialCapacity) {
        data = new Object[initialCapacity];
        free = new boolean[initialCapacity];
        nextFree = new int[initialCapacity];
        Arrays.fill(free, true);
        for (int i = 0; i < initialCapacity - 1; i++) {
            nextFree[i] = i + 1;
        }
        nextFree[initialCapacity - 1] = -1;
        freeHead = 0;
    }

    /** 添加元素，返回句柄（索引） */
    public int add(T element) {
        if (freeHead == -1) {
            grow();
        }
        int handle = freeHead;
        freeHead = nextFree[handle];
        free[handle] = false;
        data[handle] = element;
        size++;
        return handle;
    }

    /** 通过句柄删除元素 */
    @SuppressWarnings("unchecked")
    public T remove(int handle) {
        if (handle < 0 || handle >= data.length || free[handle]) {
            throw new IllegalArgumentException("Invalid or already freed handle: " + handle);
        }
        T element = (T) data[handle];
        data[handle] = null;
        free[handle] = true;
        nextFree[handle] = freeHead;
        freeHead = handle;
        size--;
        return element;
    }

    /** 通过句柄获取元素（不移除） */
    @SuppressWarnings("unchecked")
    public T get(int handle) {
        if (handle < 0 || handle >= data.length || free[handle]) {
            throw new IllegalArgumentException("Invalid or freed handle: " + handle);
        }
        return (T) data[handle];
    }

    private void grow() {
        int oldCap = data.length;
        int newCap = oldCap * 2;
        data = Arrays.copyOf(data, newCap);
        free = Arrays.copyOf(free, newCap);
        nextFree = Arrays.copyOf(nextFree, newCap);
        Arrays.fill(free, oldCap, newCap, true);
        for (int i = oldCap; i < newCap - 1; i++) {
            nextFree[i] = i + 1;
        }
        nextFree[newCap - 1] = -1;
        freeHead = oldCap;
    }

    public int size() { return size; }
}