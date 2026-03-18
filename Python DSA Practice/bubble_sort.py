def bubble_sort(numbers):
    n = len(numbers)

    for pass_numbers in range(n - 1):

        for i in range(n-1-pass_numbers):

            if numbers[i] > numbers[i+1]:
                temp = numbers[i]
                numbers[i] = numbers[i+1]
                numbers[i+1] = temp
    return numbers
print(bubble_sort([5,6,7,8,9,12,34]))