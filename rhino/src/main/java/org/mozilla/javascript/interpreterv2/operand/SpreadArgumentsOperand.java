package org.mozilla.javascript.interpreterv2.operand;

import org.mozilla.javascript.CallFrameV2;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NewLiteralStorage;
import org.mozilla.javascript.interpreterv2.InstructionSimplification;
import org.mozilla.javascript.interpreterv2.KnownType;

/**
 * Stands for all the arguments of a call with at least one spread argument. How many there are is
 * only known at runtime, so they are collected in a {@link NewLiteralStorage} on the stack. It is
 * always the only argument operand of a call, see {@link CallFrameV2#getArguments}.
 */
public final class SpreadArgumentsOperand extends Operand {
    public static final SpreadArgumentsOperand instance = new SpreadArgumentsOperand();
    public static final Operand[] ARGUMENTS = {instance};

    private SpreadArgumentsOperand() {}

    public static boolean isSpread(Operand[] arguments) {
        return arguments.length == 1 && arguments[0] == instance;
    }

    public Object[] retrieveAll(CallFrameV2 frame) {
        return ((NewLiteralStorage) frame.pop()).getValues();
    }

    @Override
    public Object retrieve(Context cx, CallFrameV2 frame) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double retrieveDouble(CallFrameV2 frame) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isDouble(CallFrameV2 frame) {
        return false;
    }

    @Override
    public int stackChange() {
        return -1;
    }

    @Override
    public KnownType getKnownType(InstructionSimplification simplifier) {
        return PopOperand.instance.getKnownType(simplifier);
    }

    @Override
    public void appendDebugString(StringBuilder sb) {
        sb.append("spreadArguments");
    }
}
