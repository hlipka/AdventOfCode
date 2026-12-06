package de.hendriklipka.aoc.matrix;

import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class IntMatrix
{
    int[][] _data;
    int _defaultInt;
    int _rows;
    int _cols;
    public IntMatrix(List<List<Integer>> data, int defaultInt)
    {
        _rows = data.size();
        _cols = data.get(0).size();
        _data = new int[_rows][_cols];
        for (int r = 0; r < _data.length; r++)
        {
            List<Integer> row = data.get(r);
            for (int c = 0; c < row.size(); c++)
            {
                _data[r][c] = row.get(c);
            }
        }
        _defaultInt = defaultInt;
    }

    private IntMatrix(int[][] data, int defaultValue)
    {
        _rows = data.length;
        _cols = data[0].length;
        _data = data.clone();
        for (int r=0; r < _rows; r++)
            _data[r]=data[r].clone();
        _defaultInt = defaultValue;
    }

    public IntMatrix(int rows, int cols, int defaultValue)
    {
        _rows = rows;
        _cols = cols;
        _data = new int[_rows][_cols];
        for (int r = 0; r < _data.length; r++)
        {
            for (int c = 0; c < cols; c++)
            {
                _data[r][c] = defaultValue;
            }
        }
        _defaultInt = defaultValue;
    }

    public static IntMatrix filledMatrix(int rows, int cols, int fillChar, int defaultChar)
    {
        final int[][] data = new int[rows][cols];
        for (int[] currentRow : data)
        {
            Arrays.fill(currentRow, fillChar);
        }
        return new IntMatrix(data, defaultChar);
    }

    public int at(Position pos)
    {
        return at(pos.row, pos.col);
    }

    public int at(int row, int col)
    {
        if (row < 0 || row >= _rows || col < 0 || col >= _cols)
        {
            return _defaultInt;
        }

        return _data[row][col];
    }

    public int[] column(int col)
    {
        int[] ints = new int[_data.length];
        for (int i = 0; i < _data.length; i++)
        {
            ints[i] = at(i, col);
        }
        return ints;
    }

    public int[] row(int row)
    {
        return _data[row];
    }

    public void set(Position pos, int i)
    {
        _data[pos.row][pos.col] = i;
    }

    public void set(int row, int col, int i)
    {
        _data[row][col] = i;
    }

    public boolean isSame(IntMatrix other)
    {
        for (int r = 0; r < _data.length; r++)
        {
            int[] row = _data[r];
            int[] otherRow = other._data[r];
            for (int c = 0; c < row.length; c++)
            {
                if (row[c] != otherRow[c])
                    return false;
            }
        }
        return true;
    }

    public IntMatrix copyOf()
    {
        int[][] copy = new int[_data.length][_data[0].length];
        for (int r = 0; r < _data.length; r++)
        {
            int[] row = _data[r];
            System.arraycopy(row, 0, copy[r], 0, row.length);
        }
        return new IntMatrix(copy, _defaultInt);
    }

    public boolean in(Position pos)
    {
        return pos.row >= 0 && pos.row < _rows && pos.col >= 0 && pos.col < _cols;
    }

    public int countInRow(int row, int i)
    {
        int count = 0;
        int[] r = _data[row];
        for (int col = 0; col < _cols; col++)
        {
            if (r[col] == i)
                count++;
        }
        return count;
    }

    public int countInCol(int col, int i)
    {
        int count = 0;
        for (int row = 0; row < _rows; col++)
        {
            if (_data[row][col] == i)
                count++;
        }
        return count;
    }

    public int count(int i)
    {
        int count = 0;
        for (int r = 0; r < _rows; r++)
            for (int col = 0; col < _cols; col++)
            {
                if (_data[r][col] == i)
                    count++;
            }
        return count;
    }

    public int count(Predicate<Integer> condition)
    {
        int count = 0;
        for (int r = 0; r < _rows; r++)
            for (int col = 0; col < _cols; col++)
            {
                if (condition.test(_data[r][col]))
                    count++;
            }
        return count;
    }

    public List<Position> allPositions()
    {
        final List<Position> positions = new ArrayList<>(_rows * _cols);
        for (int row = 0; row < rows(); row++)
        {
            for (int col = 0; col < cols(); col++)
            {
                positions.add(new Position(row, col));
            }
        }
        return positions;
    }

    public List<Position> allMatchingPositions(int x)
    {
        final List<Position> positions = new ArrayList<>(_rows * _cols);
        for (int row = 0; row < rows(); row++)
        {
            for (int col = 0; col < cols(); col++)
            {
                if (_data[row][col] == x)
                {
                    positions.add(new Position(row, col));
                }
            }
        }
        return positions;
    }

    public void print()
    {
        for (int[] row : _data)
        {
            System.out.println(StringUtils.join(row, ';'));
        }
        System.out.println("----");
    }

    public int rows()
    {
        return _rows;
    }

    public int cols()
    {
        return _cols;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        return isSame((IntMatrix) o);
    }

    @Override
    public int hashCode()
    {
        StringBuilder sb=new StringBuilder();
        for (int r=0;r<_rows;r++)
            sb.append(StringUtils.join(_data[r],",")).append(",");

        return sb.toString().hashCode();
    }

    public void add(IntMatrix other)
    {
        for (int r = 0; r < _rows; r++)
            for (int col = 0; col < _cols; col++)
                _data[r][col]=_data[r][col]+other._data[r][col];
    }

    /**
     * Flood-fills the matrix starting at the given position, to find all reachable places.
     *
     * @param start where to start the fill
     * @param canMove predicate whether a move (from one position to another) is allowed
     * @return set of positions that are reachable from the start position
     */
    public Set<Position> floodFill(Position start, BiPredicate<Position, Position> canMove)
    {
        final Set<Position> positions = new HashSet<>(_rows * _cols);
        final List<Position> toVisit = new ArrayList<>();
        toVisit.add(start);
        while (!toVisit.isEmpty())
        {
            Position currentPosition = toVisit.remove(0);
            positions.add(currentPosition);
            for (Direction d : Direction.values())
            {
                Position nextPos = currentPosition.updated(d);
                if (canMove.test(currentPosition, nextPos))
                    toVisit.add(nextPos);
            }
        }
        return positions;
    }

    public List<IntMatrix> getTransformations()
    {
        if (_rows!=_cols)
            throw new IllegalStateException();

        IntMatrix r1, r2, r3, fv,fh,fvr,fhr;

        fh=new IntMatrix(_data, _defaultInt);
        for (int r=0;r<_rows;r++)
            ArrayUtils.reverse(fh._data[r]);

        fv=new IntMatrix(_data, _defaultInt);
        for (int r = 0; r < _rows; r++)
        {
            for (int c=0;c<_cols;c++)
            {
                fv._data[r][c] = _data[_rows-r-1][c];
                fv._data[_rows-r-1][c] = _data[r][c];
            }
        }

        r1=rotate();
        r2=r1.rotate();
        r3=r2.rotate();
        fvr=fv.rotate();
        fhr=fh.rotate();

        return List.of(this, r1, r2, r3, fv, fh, fvr, fhr);
    }

    public IntMatrix rotate()
    {
        IntMatrix rot = new IntMatrix(_data, _defaultInt);
        for (int r = 0; r < _rows; r++)
        {
            for (int c = 0; c < _cols; c++)
            {
                rot._data[r][c] = _data[_cols-c-1][r];
            }
        }
        return rot;
    }
}
