import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

public class Training {

    public int leet374GuessNumberHigherOrLower(int n) {



        return 1;
    }

    public static int[] leetCode1TwoSum() {
        System.out.println("This is a test method");
        int target = 9;
        int[] nums = new int[]{12, 7, 2, 15};

        int[] indicesOfElements = new int[2];
        for (int i = 0; i < nums.length; i++)
        {

                for(int j = i+1; j < nums.length; j++){
                    if (target - nums[j] == nums[i]){
                        indicesOfElements[0]=i;
                        indicesOfElements[1]=j;
                    }
                }

        }
        System.out.println("The indexes are: " + indicesOfElements[0] + ", " + indicesOfElements[1]);
        return indicesOfElements;

    }
//---------------------------------------------------------------

    public static int leetCode13RomanToInteger(String s) {
        int result = 0;

        Map<Character, Integer> romanToIntMap =  Map.of(
                'I',1,
                'V',5,
                'X',10,
                'L',50,
                'C',100,
                'D',500,
                'M',1000
        );

        for (int i = 0; i < s.length(); i++) {
            int current = romanToIntMap.get((s.charAt(i)));
            int next = (i + 1 < s.length()) ? romanToIntMap.get((s.charAt(i+1))) : 0;

            if (current < next){
                result -= current;
            }
            else {
                result += current;
            }

        }
        System.out.println("The result is: " + result);
        return result;
    }
//---------------------------------------------------------------

    public static List<Integer> lambdaGetNumbers(List<Integer> listOfInts){

        listOfInts.removeIf(oneInt -> oneInt % 2 != 0 );
        System.out.println("The list of even integers are: " + listOfInts);
        return listOfInts;
    }

    List<Integer> listOfSomeNumbers = List.of(1,2,3,4,5);

//---------------------------------------------------------------
    public static String leet166ReturnExcelColumnTitle(int columnNumber) {
        StringBuilder sb = new StringBuilder();
        String result;

        while (columnNumber > 0) {
            columnNumber--;
            sb.append((char)('A' + columnNumber % 26));
            columnNumber /= 26;
        }

        result = sb.reverse().toString();
        return result;
    }
//---------------------------------------------------------------
    public static String leet195TenthLine() throws FileNotFoundException {
        String result = "";
/*
        try (
            BufferedReader br = new BufferedReader(new FileReader("C:\\WY\\file.txt"))){
            String line = "";
            for (int i3 = 0; i3 < 11; i3++){
                line = br.readLine();
                if ( i3 == 9) {
                    result = line;
                }

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return result;
*/
        try (
            Stream<String> lines = Files.lines(Path.of("C:\\WY\\file.txt"))) {
            result = lines.skip(9).findFirst().orElse("");
            System.out.println("result of line numer 10 is: " + result);
            return result;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int leet35SearchInsert(int[] nums, int target) {
        int left = 0;
        int right = nums.length - 1;

        while (left <= right){
            int mid = left + (right - left) / 2;

            if (nums[mid] == target) {
                return mid;
            } else if (nums[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return left;
    }

    public static int leet26RemoveDuplicatesFromSortedArray(int[] nums) {
        int lenght = nums.length;
        List<Integer> listWithoutDuplicates = new ArrayList<>();

        if (lenght == 1) {
            return lenght;
        }
        listWithoutDuplicates.add(nums[0]);
        for (int i = 0; i < (lenght -1); i++) {
            if (nums[i] == nums[i+1]){
                continue;
            }
            listWithoutDuplicates.add(nums[i+1]);
        }

        for (int i = 0; i < listWithoutDuplicates.size(); i++) {
            nums[i]  = listWithoutDuplicates.get(i);
        }

        System.out.println("listWithoutDuplicates is: " + listWithoutDuplicates);
        return listWithoutDuplicates.size();
    }


/*   CASES
    Empty Array - ok
    One digit array with 9 in the end - ok
    Normal Array without 9 in the end - ok
    Multiple 9s at the end - WiP

    a*/

    public static int[] leet66PlusOne(int[] digits) {
        if (digits == null || digits.length == 0) {
            return digits;
        }

        for (int i = digits.length - 1; i >= 0; i--) {
            if (digits[i] < 9) {
                digits[i]++;
                return digits;
            }
            digits[i] = 0;
        }

        // Every digit was 9
        int[] expandedDigits = new int[digits.length + 1];
        expandedDigits[0] = 1;
        return expandedDigits;
    }


    public static List<Integer> justTraining(){
        List<Integer> integersUpTo20 = new ArrayList<>(List.of(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15));

        Map<Integer, String> mapOfSomeValues = Map.of(
                1, "one",
                2, "Two",
                 3, "three"
        );

        List<Integer> integersStreamed = integersUpTo20.stream()
                .filter(intek -> intek < 8 )
                .map(i -> (mapOfSomeValues.get(i) != null) ? 100 : i)
                .collect(Collectors.toList());

        System.out.println("integersStreamed is: " + integersStreamed);

        return integersStreamed;
    }

    public static List<Integer> justTrainingFindSquares(){
        List<Integer> numbers = List.of(1,2,3,4,5,6,7,8,9,10);

        List<Integer> integersStreamed = numbers.stream()
                .map(i -> i*i)
                .collect(Collectors.toList());

        System.out.println("integersStreamed with roots is: " + integersStreamed);

        return integersStreamed;
    }
    public static List<Integer> justTrainingSortDistinct(){
        List<Integer> numbers = List.of(5,3,1,2,2,3,4,5,1);
        List<Integer> integersStreamed = numbers.stream()
                .distinct()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());

        return integersStreamed;
    }

    public static Optional<String> justTrainingFindFirstAName(){
        List<String> names = List.of("Tom", "Anna", "Bob", "Alex");

        return names.stream()
                .filter(name -> name.startsWith("A"))
                .findFirst();
    }

    public static Integer justTrainingFindSum(){
        List<Integer> prices = List.of(10, 20, 30, 40);

            return prices.stream()
                .mapToInt(i -> i)
                .sum();
    }

    public static  Map<Character, List<String>> justTrainingGroupByLetter() {
        List<String> words = List.of("apple", "bat", "ball", "ant", "car");

        return words.stream()
                .collect(Collectors.groupingBy(word -> word.charAt(0)));
    }
    public static  List<Integer> justTrainingFlatMapIntegers() {
        List<List<Integer>> data = List.of(
                List.of(1,2),
                List.of(3,4),
                List.of(5)
        );

        return data.stream()
                .flatMap(list -> list.stream())
                .collect(toList());

    }
}