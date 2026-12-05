package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocPuzzle;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day05 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day05().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        final List<Button> buttons = getButtons();
        Set<String> numbers = new HashSet<>();
        getNumbersA(numbers, buttons,"0", 0);
        return numbers.stream().mapToInt(i -> Integer.parseInt(i)).sum();
    }

    private @NonNull List<Button> getButtons() throws IOException
    {
        String btnData=data.getLines().getFirst();
        String[] btns=btnData.split(" ", -1);
        List<Button> buttons = new ArrayList<>();
        for (String b: btns)
        {
            b=b.trim();
            if (b.equals("[oct]"))
            {
                buttons.add(new Oct());
            }
            else if (b.equals("[bksp]"))
            {
                buttons.add(new BackSpace());
            }
            else if (b.startsWith("[/"))
            {
                buttons.add(new Div(b.charAt(2)));
            }
            else if (b.startsWith("[*"))
            {
                buttons.add(new Mul(b.charAt(2)));
            }
            else if (b.contains("->"))
            {
                buttons.add(new Replace(b.charAt(1), b.charAt(4)));
            }
            else
            {
                buttons.add(new Append(b.charAt(1)));
            }
        }
        return buttons;
    }

    private void getNumbersA(final Set<String> numbers, final List<Button> buttons, String current, final int depth)
    {
        while(current.startsWith("0"))
            current=current.substring(1);
        if (current.isEmpty())
        {
            current="0";
        }
        numbers.add(current);
        if (depth>2)
            return;
        for (Button b: buttons)
        {
            String next=b.press(current);
            getNumbersA(numbers, buttons, next, depth+1);
        }
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        final List<Button> buttons = getButtons();
        Set<String> numbers = new HashSet<>();
        getNumbersB(numbers, buttons,"0");
        return numbers.stream().mapToInt(i -> Integer.parseInt(i)).sum();
    }

    private interface Button
    {
        // it would probably be better to do all of this with numbers, but the current implementation is done in 6ms for part 2
        String press(String current);
    }

    private void getNumbersB(final Set<String> numbers, final List<Button> buttons, String current)
    {
        if (current.length()>4)
            return;
        while(current.startsWith("0"))
            current=current.substring(1);
        if (current.isEmpty())
        {
            current="0";
        }
        if (numbers.contains(current))
            return;
        numbers.add(current);
        for (Button b: buttons)
        {
            String next=b.press(current);
            getNumbersB(numbers, buttons, next);
        }
    }

    private static class Append implements Button
    {
        private final String num;

        private Append(final char num)
        {
            this.num = ""+num;
        }

        public String press(String current)
        {
            return current+num;
        }
    }
    private static class Replace implements Button
    {
        char _num1, _num2;
        private Replace(final char num1, char num2)
        {
            _num1=num1;
            _num2=num2;
        }

        public String press(String current)
        {
            return current.replace(_num1, _num2);
        }
    }
    private static class BackSpace implements Button
    {
        public String press(String current)
        {
            if (current.isEmpty())
                return current;
            return current.substring(0, current.length() - 1);
        }
    }
    private static class Mul implements Button
    {
        private final int num;

        private Mul(final char num)
        {
            this.num = ((int)num)-'0';
        }

        public String press(String current)
        {
            return Integer.toString(Integer.parseInt(current)*num);
        }
    }

    private static class Div implements Button
    {
        private final int num;

        private Div(final char num)
        {
            this.num = ((int)num)-'0';
        }

        public String press(String current)
        {
            return Integer.toString(Integer.parseInt(current)/num);
        }
    }
    private static class Oct implements Button
    {

        public String press(String current)
        {
            int num=Integer.parseInt(current);
            return Integer.toOctalString(num);
        }
    }
}
