/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.javascript.tests.es6;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.mozilla.javascript.BaseFunction;
import org.mozilla.javascript.CompilerEnvirons;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Parser;
import org.mozilla.javascript.Ref;
import org.mozilla.javascript.RefCallable;
import org.mozilla.javascript.TopLevel;
import org.mozilla.javascript.ast.AstRoot;
import org.mozilla.javascript.testutils.Utils;

/**
 * Tests for spread arguments in calls: function, method, optional, super and direct eval calls and
 * 'new'.
 */
public class CallSpreadTest {

    @Test
    public void function() {
        String code = "function f(a, b, c) { return [a, b, c].join(); } f(...[1, 2, 3])";
        Utils.assertWithAllModes_ES6("1,2,3", code);
    }

    @Test
    public void nothing() {
        String code = "function f() { return arguments.length; } f(...[])";
        Utils.assertWithAllModes_ES6(0, code);
    }

    @Test
    public void onlyEmptySpreads() {
        String code = "function f() { return arguments.length; } f(...[], ...'', ...[])";
        Utils.assertWithAllModes_ES6(0, code);
    }

    @Test
    public void restArgumentsPassedOn() {
        String code =
                "function g(a, b) { return a + '-' + b; }\n"
                        + "function f(...args) { return g(...args); }\n"
                        + "f(1, 2)";
        Utils.assertWithAllModes_ES6("1-2", code);
    }

    @Test
    public void argumentsObject() {
        String code =
                "function g(a, b) { return a + '-' + b; }\n"
                        + "function f() { return g(...arguments); }\n"
                        + "f(1, 2)";
        Utils.assertWithAllModes_ES6("1-2", code);
    }

    @Test
    public void first() {
        String code = "function f(...r) { return r.join(); } f(...[1, 2], 3)";
        Utils.assertWithAllModes_ES6("1,2,3", code);
    }

    @Test
    public void middle() {
        String code = "function f(...r) { return r.join(); } f(0, ...[1, 2], 3)";
        Utils.assertWithAllModes_ES6("0,1,2,3", code);
    }

    @Test
    public void last() {
        String code = "function f(...r) { return r.join(); } f(0, ...[1, 2])";
        Utils.assertWithAllModes_ES6("0,1,2", code);
    }

    @Test
    public void several() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "f(0, ...[1, 2], 3, ...[], ...[4], 5, ...'ab')";
        Utils.assertWithAllModes_ES6("0,1,2,3,4,5,a,b", code);
    }

    @Test
    public void trailingComma() {
        String code = "function f(...r) { return r.join(); } f(...[1, 2],)";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void fewerThanParameters() {
        String code =
                "function f(a, b, c) {\n"
                        + "  return a + '/' + b + '/' + c + '/' + arguments.length;\n"
                        + "}\n"
                        + "f(...[1], 2)";
        Utils.assertWithAllModes_ES6("1/2/undefined/2", code);
    }

    @Test
    public void moreThanParameters() {
        String code =
                "function f(a) {\n"
                        + "  return a + '/' + arguments.length + '/' + arguments[2];\n"
                        + "}\n"
                        + "f(...[1, 2], 3)";
        Utils.assertWithAllModes_ES6("1/3/3", code);
    }

    @Test
    public void restParameterAfterOthers() {
        String code =
                "function f(a, b, ...r) {\n"
                        + "  return a + '/' + b + '/' + r.join() + '/' + r.length;\n"
                        + "}\n"
                        + "f(...[1, 2, 3], 4)";
        Utils.assertWithAllModes_ES6("1/2/3,4/2", code);
    }

    @Test
    public void restParameterEmpty() {
        String code =
                "function f(a, b, ...r) { return a + '/' + b + '/' + r.length; }\n"
                        + "f(...[1])";
        Utils.assertWithAllModes_ES6("1/undefined/0", code);
    }

    @Test
    public void defaultParameter() {
        String code =
                "function f(a, b = 7) { return a + '/' + b; }\n"
                        + "f(...[1]) + ' ' + f(...[1, undefined]) + ' ' + f(...[1, 2])";
        Utils.assertWithAllModes_ES6("1/7 1/7 1/2", code);
    }

    @Test
    public void destructuringParameter() {
        String code =
                "function f({ a }, [b]) { return a + '/' + b; }\n"
                        + "f(...[{ a: 1 }, [2]])";
        Utils.assertWithAllModes_ES6("1/2", code);
    }

    @Test
    public void holesBecomeUndefined() {
        String code =
                "function f(...r) {\n"
                        + "  return r.length + '/' + (0 in r) + '/' + r[0];\n"
                        + "}\n"
                        + "f(...[, 1])";
        Utils.assertWithAllModes_ES6("2/true/undefined", code);
    }

    @Test
    public void string() {
        String code = "function f(...r) { return r.join('|'); } f(...'a\\u{1F600}b')";
        Utils.assertWithAllModes_ES6("a|😀|b", code);
    }

    @Test
    public void set() {
        String code = "function f(...r) { return r.join(); } f(...new Set([1, 2, 1]))";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void map() {
        String code =
                "function f(...r) { return r.join('|'); }\n"
                        + "f(...new Map([[1, 2], [3, 4]]))";
        Utils.assertWithAllModes_ES6("1,2|3,4", code);
    }

    @Test
    public void typedArray() {
        String code = "function f(...r) { return r.join(); } f(...new Uint8Array([1, 2]))";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void generator() {
        String code =
                "function* g() { yield 1; yield 2; return 3; }\n"
                        + "function f(...r) { return r.join(); }\n"
                        + "f(...g())";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void customIterator() {
        String code =
                "var it = {\n"
                        + "  [Symbol.iterator]() {\n"
                        + "    var i = 0;\n"
                        + "    return { next() { return { value: i, done: i++ > 2 }; } };\n"
                        + "  }\n"
                        + "};\n"
                        + "function f(...r) { return r.join(); }\n"
                        + "f(...it)";
        Utils.assertWithAllModes_ES6("0,1,2", code);
    }

    @Test
    public void numberWithIterator() {
        String code =
                "Number.prototype[Symbol.iterator] = function* () { yield +this; };\n"
                        + "function f(...r) { return r.join(); }\n"
                        + "var n = 2.5;\n"
                        + "f(...1, ...7, ...3.5, ...n)";
        Utils.assertWithAllModes_ES6("1,7,3.5,2.5", code);
    }

    @Test
    public void numbersAndDoubles() {
        String code =
                "function f(...r) { return r.map(e => typeof e + e).join(); }\n"
                        + "var x = 1.5;\n"
                        + "f(x + 1, ...[x], x * 2, 7)";
        Utils.assertWithAllModes_ES6("number2.5,number1.5,number3,number7", code);
    }

    @Test
    public void method() {
        String code =
                "var o = { k: 5, m(a, b) { return this.k + a + b; } };\n"
                        + "o.m(...[1, 2])";
        Utils.assertWithAllModes_ES6(8, code);
    }

    @Test
    public void computedMethod() {
        String code =
                "var o = { k: 5, m(a, b) { return this.k + a + b; } };\n"
                        + "var n = 'm';\n"
                        + "o[n](...[1, 2])";
        Utils.assertWithAllModes_ES6(8, code);
    }

    @Test
    public void methodOfPrimitive() {
        String code = "'abc'.concat(...['d', 'e'])";
        Utils.assertWithAllModes_ES6("abcde", code);
    }

    @Test
    public void builtinFunction() {
        String code = "Math.max(...[1, 5, 3], 4)";
        Utils.assertWithAllModes_ES6(5, code);
    }

    @Test
    public void arrayPush() {
        String code = "var a = [1]; a.push(...[2, 3], ...a); a.join()";
        Utils.assertWithAllModes_ES6("1,2,3,1", code);
    }

    @Test
    public void immediatelyInvokedFunction() {
        String code = "(function (a, b) { return a + b; })(...[1, 2])";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void arrowFunction() {
        String code = "((a, b) => a + b)(...[1, 2])";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void resultOfCall() {
        String code =
                "function f(...a) { return (...b) => a.concat(b).join(); }\n"
                        + "f(...[1, 2])(...[3], 4)";
        Utils.assertWithAllModes_ES6("1,2,3,4", code);
    }

    @Test
    public void localFunction() {
        String code =
                "(function () {\n"
                        + "  var f = (a, b) => a + b;\n"
                        + "  let l = [1, 2];\n"
                        + "  return f(...l);\n"
                        + "})()";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void nested() {
        String code =
                "function f(...r) { return r.length + ':' + r.join(); }\n"
                        + "f(...[1, f(...[2, 3])], f(4, ...[f(...'xy')]))";
        Utils.assertWithAllModes_ES6("3:1,2:2,3,2:4,2:x,y", code);
    }

    @Test
    public void insideArrayLiteral() {
        String code = "function f(...r) { return r; } [0, ...f(...[1, 2]), 3].join()";
        Utils.assertWithAllModes_ES6("0,1,2,3", code);
    }

    @Test
    public void thisIsUndefinedInStrictFunction() {
        String code =
                "function f() { 'use strict'; return this === undefined; }\n"
                        + "f(...[1])";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void thisIsGlobalInSloppyFunction() {
        String code = "var g = this; function f() { return this === g; } f(...[1])";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void callAndApply() {
        String code =
                "function f(...r) { return this.k + r.join(); }\n"
                        + "f.call(...[{ k: 'a' }, 1, 2]) + f.apply(...[{ k: 'b' }, [3, 4]])";
        Utils.assertWithAllModes_ES6("a1,2b3,4", code);
    }

    @Test
    public void callWithoutArguments() {
        String code =
                "function f() {\n"
                        + "  'use strict';\n"
                        + "  return this + '/' + arguments.length;\n"
                        + "}\n"
                        + "f.call(...[]) + f.apply(...[]) + f.call(...[1])";
        Utils.assertWithAllModes_ES6("undefined/0undefined/01/0", code);
    }

    @Test
    public void callAndSpread() {
        String code =
                "function f(...r) { return this.k + r.join(); }\n"
                        + "f.call({ k: 'a' }, ...[1, 2])";
        Utils.assertWithAllModes_ES6("a1,2", code);
    }

    @Test
    public void callOfCall() {
        String code =
                "function f(...r) { return this.k + r.join(); }\n"
                        + "f.call.call(...[f, { k: 'a' }, 1, 2])";
        Utils.assertWithAllModes_ES6("a1,2", code);
    }

    @Test
    public void boundFunction() {
        String code =
                "function f(...r) { return this.k + r.join(); }\n"
                        + "f.bind({ k: 'a' }, 1, 2)(...[3, 4])";
        Utils.assertWithAllModes_ES6("a1,2,3,4", code);
    }

    @Test
    public void boundFunctionWithParameters() {
        String code =
                "function f(a, b, c, d) { return [a, b, c, d].join(); }\n"
                        + "f.bind(null, 1, 2)(...[3, 4])";
        Utils.assertWithAllModes_ES6("1,2,3,4", code);
    }

    @Test
    public void boundTwice() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "f.bind(null, 1).bind(null, 2)(...[3, 4])";
        Utils.assertWithAllModes_ES6("1,2,3,4", code);
    }

    @Test
    public void bindWithSpread() {
        String code = "function f(...r) { return r.join(); } f.bind(...[null, 1, 2])(3)";
        Utils.assertWithAllModes_ES6("1,2,3", code);
    }

    @Test
    public void proxy() {
        String code =
                "var p = new Proxy(function () {}, {\n"
                        + "  apply(t, th, args) { return args.join('|'); }\n"
                        + "});\n"
                        + "p(...[1, 2], 3)";
        Utils.assertWithAllModes_ES6("1|2|3", code);
    }

    @Test
    public void optional() {
        String code =
                "var o = { m(...r) { return r.join(); } };\n"
                        + "o.m?.(...[1, 2]) + '/' + o?.m(...[3]) + '/' + o.n?.(...[4])";
        Utils.assertWithAllModes_ES6("1,2/3/undefined", code);
    }

    @Test
    public void optionalDoesNotEvaluateArguments() {
        String code = "var n = 0, f = null; f?.(...[n++]); n";
        Utils.assertWithAllModes_ES6(0, code);
    }

    @Test
    public void optionalFunction() {
        String code = "function f(...r) { return r.join(); } f?.(0, ...[1, 2])";
        Utils.assertWithAllModes_ES6("0,1,2", code);
    }

    @Test
    public void newExpression() {
        String code =
                "function C(a, b) {\n"
                        + "  this.s = a + '-' + b + '-' + arguments.length;\n"
                        + "}\n"
                        + "new C(...[1, 2], 3).s";
        Utils.assertWithAllModes_ES6("1-2-3", code);
    }

    @Test
    public void newNothing() {
        String code = "function C() { this.n = arguments.length; } new C(...[]).n";
        Utils.assertWithAllModes_ES6(0, code);
    }

    @Test
    public void newRestParameter() {
        String code =
                "function C(a, ...r) { this.s = a + '/' + r.join(); }\n"
                        + "new C(...[1, 2, 3]).s";
        Utils.assertWithAllModes_ES6("1/2,3", code);
    }

    @Test
    public void newKeepsPrototype() {
        String code =
                "function C() {}\n"
                        + "var c = new C(...[1]);\n"
                        + "c instanceof C && Object.getPrototypeOf(c) === C.prototype";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void newReturnsObject() {
        String code = "function C(a) { return { r: a }; } new C(...[4]).r";
        Utils.assertWithAllModes_ES6(4, code);
    }

    @Test
    public void newTarget() {
        String code = "function C() { this.t = new.target === C; } new C(...[1]).t";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void newBuiltin() {
        String code =
                "new Date(...[\n"
                        + "  2020,\n"
                        + "  1,\n"
                        + "  3\n"
                        + "]).getDate() + '/' + new Array(...[\n"
                        + "  1,\n"
                        + "  2,\n"
                        + "  3\n"
                        + "]).join() + '/' + new Array(...[\n"
                        + "  4\n"
                        + "]).length";
        Utils.assertWithAllModes_ES6("3/1,2,3/4", code);
    }

    @Test
    public void newMember() {
        String code = "var ns = { C: function (a) { this.a = a; } }; new ns.C(...[3]).a";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void newBoundFunction() {
        String code =
                "function C(...r) { this.s = r.join(); }\n"
                        + "var B = C.bind(null, 1);\n"
                        + "new B(...[2, 3]).s";
        Utils.assertWithAllModes_ES6("1,2,3", code);
    }

    @Test
    public void newProxy() {
        String code =
                "var P = new Proxy(function () {}, {\n"
                        + "  construct(t, args) { return { s: args.join('|') }; }\n"
                        + "});\n"
                        + "new P(...[1, 2]).s";
        Utils.assertWithAllModes_ES6("1|2", code);
    }

    @Test
    public void superMethod() {
        String code =
                "var o = { k: 'k', m(...r) { return super.m(...r, 9); } };\n"
                        + "Object.setPrototypeOf(o, {\n"
                        + "  m(...r) { return this.k + r.join(); }\n"
                        + "});\n"
                        + "o.m(1, 2)";
        Utils.assertWithAllModes_ES6("k1,2,9", code);
    }

    @Test
    public void superComputed() {
        String code =
                "var o = { k: 'k', f(...r) { return super['m'](...r); } };\n"
                        + "Object.setPrototypeOf(o, {\n"
                        + "  m(...r) { return this.k + r.join(); }\n"
                        + "});\n"
                        + "o.f(1, 2)";
        Utils.assertWithAllModes_ES6("k1,2", code);
    }

    @Test
    public void directEval() {
        String code = "(function () { var x = 4; return eval(...['x', 'y']); })()";
        Utils.assertWithAllModes_ES6(4, code);
    }

    @Test
    public void directEvalWithoutArguments() {
        String code = "(function () { return typeof eval(...[]); })()";
        Utils.assertWithAllModes_ES6("undefined", code);
    }

    @Test
    public void directEvalSecondIsIgnored() {
        String code = "(function () { var x = 4; return eval('x', ...[1, 2]); })()";
        Utils.assertWithAllModes_ES6(4, code);
    }

    @Test
    public void indirectEval() {
        String code =
                "var x = 'global';\n"
                        + "(function () { var x = 'local'; return (0, eval)(...['x']); })()";
        Utils.assertWithAllModes_ES6("global", code);
    }

    @Test
    public void optionalEval() {
        String code = "(function () { return eval?.(...['1+2']); })()";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void ownFunctionNamedEval() {
        String code =
                "(function () {\n"
                        + "  function eval(a, b) { return a + b; }\n"
                        + "  return eval(...[1, 2]);\n"
                        + "})()";
        Utils.assertWithAllModes_ES6(3, code);
    }

    @Test
    public void evaluationOrder() {
        String code =
                "var l = [];\n"
                        + "function t(n, v) { l.push(n); return v; }\n"
                        + "function* g() { l.push('start'); yield 1; l.push('end'); }\n"
                        + "t('f', {\n"
                        + "  get m() { l.push('get'); return () => 0; }\n"
                        + "})[t('key', 'm')](t(1), ...g(), t(2), ...t(3, []));\n"
                        + "l.join()";
        Utils.assertWithAllModes_ES6("f,key,get,1,start,end,2,3", code);
    }

    @Test
    public void spreadBeforeLaterArguments() {
        String code =
                "var a = [1, 2];\n"
                        + "function f(...r) { return r.join(); }\n"
                        + "f(...a, a.push(3), ...a)";
        Utils.assertWithAllModes_ES6("1,2,3,1,2,3", code);
    }

    @Test
    public void arrayIsCopied() {
        String code =
                "var a = [1, 2];\n"
                        + "function f(x) { x = 5; arguments[1] = 6; return a.join(); }\n"
                        + "f(...a)";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void restArrayIsCopied() {
        String code =
                "var a = [1, 2];\n"
                        + "function f(...r) { r.push(3); return r === a || a.length; }\n"
                        + "f(...a)";
        Utils.assertWithAllModes_ES6(2, code);
    }

    @Test
    public void sloppyArgumentsAreMapped() {
        String code = "function f(x) { arguments[0] = 9; return x; } f(...[1])";
        Utils.assertWithAllModes_ES6(9, code);
    }

    @Test
    public void calleeCheckedAfterArguments() {
        String code =
                "var n = 0;\n"
                        + "try {\n"
                        + "  (void 0)(...[n++]);\n"
                        + "} catch (e) {\n"
                        + "  e instanceof TypeError && n\n"
                        + "}";
        Utils.assertWithAllModes_ES6(1, code);
    }

    @Test
    public void notAFunction() {
        String code =
                "var o = {};\n"
                        + "try {\n"
                        + "  o.m(...[1]);\n"
                        + "  'no error'\n"
                        + "} catch (e) {\n"
                        + "  e instanceof TypeError\n"
                        + "}";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void notAConstructor() {
        String code =
                "try {\n"
                        + "  new (() => 1)(...[1]);\n"
                        + "  'no error'\n"
                        + "} catch (e) {\n"
                        + "  e instanceof TypeError\n"
                        + "}";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void newNumber() {
        String code =
                "var n = 5;\n"
                        + "try {\n"
                        + "  new n(...[1]);\n"
                        + "  'no error'\n"
                        + "} catch (e) {\n"
                        + "  e instanceof TypeError\n"
                        + "}";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void spreadNull() {
        String code =
                "function f() { return 'called'; }\n"
                        + "try { f(...null) } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void spreadUndefined() {
        String code =
                "function f() { return 'called'; }\n"
                        + "try { f(1, ...undefined) } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void spreadNumber() {
        String code =
                "function f() { return 'called'; }\n"
                        + "try { f(...5) } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void spreadObject() {
        String code =
                "function f() { return 'called'; }\n"
                        + "try { f(...{ length: 1 }) } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void spreadNullInNew() {
        String code =
                "function C() {}\n"
                        + "try {\n"
                        + "  new C(...null);\n"
                        + "  'no error'\n"
                        + "} catch (e) {\n"
                        + "  e instanceof TypeError\n"
                        + "}";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void errorInIterator() {
        String code =
                "var n = 0;\n"
                        + "var it = {\n"
                        + "  [Symbol.iterator]() { return { next() { throw 'e'; } }; }\n"
                        + "};\n"
                        + "try { (() => 0)(...it, n++) } catch (e) { e + n }";
        Utils.assertWithAllModes_ES6("e0", code);
    }

    @Test
    public void errorInArgument() {
        String code =
                "var n = 0;\n"
                        + "function t() { throw 'e'; }\n"
                        + "try { (() => 0)(...[t()], n++) } catch (e) { e + n }";
        Utils.assertWithAllModes_ES6("e0", code);
    }

    @Test
    public void errorInArgumentAfterSpread() {
        String code =
                "function t() { throw 'e'; }\n"
                        + "function f() { return 'called'; }\n"
                        + "var r;\n"
                        + "try { r = f(...[1], t()) } catch (e) { r = e }\n"
                        + "r + f(...[1])";
        Utils.assertWithAllModes_ES6("ecalled", code);
    }

    @Test
    public void errorInCallee() {
        String code = "function f(a) { throw a; } try { f(...['x']) } catch (e) { e }";
        Utils.assertWithAllModes_ES6("x", code);
    }

    @Test
    public void recursion() {
        String code =
                "function f(n, ...r) {\n"
                        + "  return n === 0 ? r.join() : f(n - 1, ...r, n);\n"
                        + "}\n"
                        + "f(5)";
        Utils.assertWithAllModes_ES6("5,4,3,2,1", code);
    }

    @Test
    public void deepTailCalls() {
        String code =
                "'use strict';\n"
                        + "function f(n, a) { return n === 0 ? a : f(...[n - 1, a + n]); }\n"
                        + "f(200, 0)";
        Utils.assertWithAllModes_ES6(20100, code);
    }

    @Test
    public void returnInTryFinally() {
        String code =
                "var l = [];\n"
                        + "function f(...r) { l.push(r.join()); return r.length; }\n"
                        + "function g() {\n"
                        + "  try { return f(...[1, 2]); } finally { f(...[3]); }\n"
                        + "}\n"
                        + "g() + l.join('|')";
        Utils.assertWithAllModes_ES6("21,2|3", code);
    }

    @Test
    public void inLoop() {
        String code =
                "function f(a, b) { return a * b; }\n"
                        + "var s = 0;\n"
                        + "for (var i = 0; i < 100; i++) { s += f(...[i, 2]); }\n"
                        + "s";
        Utils.assertWithAllModes_ES6(9900, code);
    }

    @Test
    public void inCondition() {
        String code =
                "function f(...r) {\n"
                        + "  return r.length;\n"
                        + "} (f(...[1, 2]) > 1 && f(...[]) === 0) ? 'y' : 'n'";
        Utils.assertWithAllModes_ES6("y", code);
    }

    @Test
    public void spreadOfConditional() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "var c = true;\n"
                        + "f(...c ? [1, 2] : [3], ...!c && [] || [4])";
        Utils.assertWithAllModes_ES6("1,2,4", code);
    }

    @Test
    public void spreadOfAssignment() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "var a;\n"
                        + "f(...a = [1, 2]) + '/' + a.length";
        Utils.assertWithAllModes_ES6("1,2/2", code);
    }

    @Test
    public void spreadOfArrowResult() {
        String code = "function f(...r) { return r.join(); } f(...(x => [x, x])(3))";
        Utils.assertWithAllModes_ES6("3,3", code);
    }

    @Test
    public void manyArguments() {
        String code =
                "var a = [];\n"
                        + "for (var i = 0; i < 5000; i++) a.push(i);\n"
                        + "function f(...r) { return r.length + arguments.length + r[4999]; }\n"
                        + "f(...a, ...a)";
        Utils.assertWithAllModes_ES6(24999, code);
    }

    @Test
    public void manyArgumentsInSource() {
        StringBuilder args = new StringBuilder("0");
        for (int i = 1; i < 300; i++) {
            args.append(i % 3 == 0 ? ", ...[" + i + "]" : ", " + i);
        }
        String code =
                "function f() { return arguments.length + '/' + arguments[299]; }\n"
                        + "f("
                        + args
                        + ")";
        Utils.assertWithAllModes_ES6("300/299", code);
    }

    @Test
    public void inGenerator() {
        String code =
                "function* g(a) {\n"
                        + "  var x = 1;\n"
                        + "  yield Math.max(...a, x);\n"
                        + "  yield [].concat(...a, x).join();\n"
                        + "}\n"
                        + "var i = g([1, 3, 2]);\n"
                        + "i.next().value + '/' + i.next().value";
        Utils.assertWithAllModes_ES6("3/1,3,2,1", code);
    }

    @Test
    public void generatorFunction() {
        String code = "function* g(...r) { yield* r; } [...g(...[1, 2])].join()";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void insideWith() {
        String code =
                "var o = { m(...r) { return (this === o) + r.join(); } };\n"
                        + "with (o) { m(...[1, 2]) }";
        Utils.assertWithAllModes_ES6("true1,2", code);
    }

    @Test
    public void taggedTemplateStillWorks() {
        String code =
                "function f(s, ...v) { return s.join('_') + v.join(); }\n"
                        + "f`a${1}b${2}` + f(...[['x', 'y'], 3])";
        Utils.assertWithAllModes_ES6("a_b_1,2x_y3", code);
    }

    @Test
    public void callback() {
        String code = "[[1, 2], [3, 4]].map(a => Math.max(...a)).join()";
        Utils.assertWithAllModes_ES6("2,4", code);
    }

    @Test
    public void reflectConstruct() {
        String code =
                "function C(...r) { this.s = r.join(); }\n"
                        + "Reflect.construct(...[C, [1, 2]]).s";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void sortedCopyOfArguments() {
        String code =
                "function f() { return [...arguments].sort().join(); }\n"
                        + "f(...[3, 1], 2)";
        Utils.assertWithAllModes_ES6("1,2,3", code);
    }

    @Test
    public void directCallCandidateWithSpread() {
        String code =
                "function add(a, b) { return a + b; }\n"
                        + "function g(x) {\n"
                        + "  return add(x, 1) + add(...[x, 2]) + add(...[x], 3);\n"
                        + "}\n"
                        + "g(1)";
        Utils.assertWithAllModes_ES6(9, code);
    }

    @Test
    public void directCallOneParameter() {
        String code =
                "function id(a) { return a; }\n"
                        + "function g(x) {\n"
                        + "  return id(...x) + '/' + id(x.length) + '/' + id(...[]);\n"
                        + "}\n"
                        + "g([1, 2, 3])";
        Utils.assertWithAllModes_ES6("1/3/undefined", code);
    }

    @Test
    public void directNewCandidateWithSpread() {
        String code =
                "function P(a) { this.a = a; }\n"
                        + "function g(x) { return new P(...x).a + '/' + new P(x.length).a; }\n"
                        + "g([1, 2, 3])";
        Utils.assertWithAllModes_ES6("1/3", code);
    }

    @Test
    public void numericVariables() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "function g() {\n"
                        + "  var x = 1, y = 2.5;\n"
                        + "  x++;\n"
                        + "  return f(x, ...[y, x + y], y * 2);\n"
                        + "}\n"
                        + "g()";
        Utils.assertWithAllModes_ES6("2,2.5,4.5,5", code);
    }

    @Test
    public void applyWithRestParameter() {
        String code =
                "function f(...r) { return r.join(); }\n"
                        + "f.apply(null, [\n"
                        + "  1,\n"
                        + "  2\n"
                        + "]) + '/' + f.apply(null, []) + '/' + f.apply(null)";
        Utils.assertWithAllModes_ES6("1,2//", code);
    }

    @Test
    public void applyWithParameterAndRestParameter() {
        String code =
                "function f(a, ...r) { return a + ':' + r.join(); }\n"
                        + "f.apply(null, [1, 2, 3]) + '/' + f.apply(null, [1])";
        Utils.assertWithAllModes_ES6("1:2,3/1:", code);
    }

    @Test
    public void bindWithRestParameter() {
        String code =
                "function f(a, ...r) { return a + ':' + r.join(); }\n"
                        + "f.bind(null, 1, 2)(3, 4) + '/' + f.bind(null, 1)(2) + '/'\n"
                        + "  + f.bind(null)(1, 2.5)";
        Utils.assertWithAllModes_ES6("1:2,3,4/1:2/1:2.5", code);
    }

    @Test
    public void bindMoreParametersThanBound() {
        String code =
                "function f(a, b, c, ...r) {\n"
                        + "  return [a, b, c].join() + ':' + r.join();\n"
                        + "}\n"
                        + "f.bind(null, 1)(2, 3, 4, 5) + '/' + f.bind(null, 1, 2, 3, 4)(5)";
        Utils.assertWithAllModes_ES6("1,2,3:4,5/1,2,3:4,5", code);
    }

    @Test
    public void arrayLiteralWithYield() {
        String code =
                "function* g() { return [...[1], (yield 5), ...(yield 6)].join(); }\n"
                        + "var i = g();\n"
                        + "i.next();\n"
                        + "i.next(7);\n"
                        + "i.next([8, 9]).value";
        Utils.assertWithAllModes_ES6("1,7,8,9", code);
    }

    @Test
    public void arrayLiteralNumberWithIterator() {
        String code =
                "Number.prototype[Symbol.iterator] = function* () { yield +this; };\n"
                        + "var n = 2.5;\n"
                        + "[...1, ...7, ...3.5, ...n].join()";
        Utils.assertWithAllModes_ES6("1,7,3.5,2.5", code);
    }

    @Test
    public void newEval() {
        String code = "try { new eval(...['1']); 'no error' } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void newOwnFunctionNamedEval() {
        String code =
                "(function () {\n"
                        + "  function eval(a, b) { this.s = a + '-' + b; }\n"
                        + "  return new eval(...[1, 2]).s;\n"
                        + "})()";
        Utils.assertWithAllModes_ES6("1-2", code);
    }

    @Test
    public void nextMethodIsReadOnce() {
        String code =
                "var n = 0;\n"
                        + "var it = {\n"
                        + "  [Symbol.iterator]() {\n"
                        + "    var i = 0;\n"
                        + "    return { get next() { n++; return () => ({ done: i++ > 2 }); } };\n"
                        + "  }\n"
                        + "};\n"
                        + "(function () { return arguments.length + '/' + n; })(...it)";
        Utils.assertWithAllModes_ES6("3/1", code);
    }

    @Test
    public void iteratorIsNotAnObject() {
        String code =
                "var it = { [Symbol.iterator]() { return 5; } };\n"
                        + "try { Math.max(...it); } catch (e) { e instanceof TypeError }";
        Utils.assertWithAllModes_ES6(true, code);
    }

    @Test
    public void replacedArrayIterator() {
        String code =
                "Array.prototype[Symbol.iterator] = function* () { yield 'x'; };\n"
                        + "''.concat(...[1, 2])";
        Utils.assertWithAllModes_ES6("x", code);
    }

    @Test
    public void argumentsOfCallerAreNotChanged() {
        String code =
                "function g(a) { return a; }\n"
                        + "function f(a) {\n"
                        + "  var r = g(...[7]);\n"
                        + "  return [a, r, arguments.length, arguments[0]].join();\n"
                        + "}\n"
                        + "f(1, 2)";
        Utils.assertWithAllModes_ES6("1,7,2,1", code);
    }

    @Test
    public void resultInExpression() {
        String code =
                "function f(...r) { return r.length; }\n"
                        + "function g(x) { return x + f(...'ab', 'c') + 'x' + -f(...[x], 1); }\n"
                        + "g(4)";
        Utils.assertWithAllModes_ES6("7x-2", code);
    }

    @Test
    public void resultAsTarget() {
        String code =
                "var o = { x: 1, y: 2 };\n"
                        + "function f() { return o; }\n"
                        + "f(...[1]).x = 5;\n"
                        + "f(...[1]).x++;\n"
                        + "delete f(...[]).y;\n"
                        + "JSON.stringify(o)";
        Utils.assertWithAllModes_ES6("{\"x\":6}", code);
    }

    @Test
    public void inForInitializer() {
        String code =
                "function f(...r) { return r; }\n"
                        + "var s = '';\n"
                        + "for (var a = f(...'x' in {} ? [1] : [2, 3]); a.length; ) s += a.pop();\n"
                        + "s";
        Utils.assertWithAllModes_ES6("32", code);
    }

    @Test
    public void inDefaultParameter() {
        String code =
                "function g(...r) { return r.join(); }\n"
                        + "function f(a = g(...[1, 2])) { return a; }\n"
                        + "f()";
        Utils.assertWithAllModes_ES6("1,2", code);
    }

    @Test
    public void lineNumberAfterMultiLineArguments() {
        String code =
                "function t() { throw new Error('x'); }\n"
                        + "try {\n"
                        + "  t(\n"
                        + "    ...[1],\n"
                        + "    2);\n"
                        + "} catch (e) { e.stack.split('\\n')[1].trim() }";
        Utils.assertWithAllModes_ES6("at test.js:3", code);
    }

    @Test
    public void refCall() {
        String code = "ref(...[1, 2], 3) = 'v'; log";
        Utils.runWithAllModes(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ES6);
                    TopLevel scope = cx.initStandardObjects();
                    scope.put("ref", scope, new RefFunction(scope));
                    assertEquals("1,2,3=v", cx.evaluateString(scope, code, "test", 1, null));
                    return null;
                });
    }

    /** A function whose call can be the target of an assignment. */
    private static class RefFunction extends BaseFunction implements RefCallable {
        private final TopLevel scope;

        RefFunction(TopLevel scope) {
            super(scope);
            this.scope = scope;
        }

        @Override
        public Ref refCall(Context cx, Object thisObj, Object[] args) {
            String key =
                    Arrays.stream(args).map(Context::toString).collect(Collectors.joining(","));
            return new Ref() {
                @Override
                public Object get(Context cx) {
                    return key;
                }

                @Override
                public Object set(Context cx, Object value) {
                    scope.put("log", scope, key + "=" + value);
                    return value;
                }
            };
        }
    }

    @Test
    public void syntaxErrorParenthesized() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f((...[1]))");
    }

    @Test
    public void syntaxErrorUnary() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(-...[1])");
    }

    @Test
    public void syntaxErrorBinaryOperand() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(1 + ...[1])");
    }

    @Test
    public void syntaxErrorStatement() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "...[1]");
    }

    @Test
    public void syntaxErrorAssignment() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "x = ...[1]");
    }

    @Test
    public void syntaxErrorReturnValue() {
        Utils.assertEvaluatorExceptionES6(
                "syntax error (test#1)", "(function () { return ...[1]; })");
    }

    @Test
    public void syntaxErrorTwice() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(... ...[1])");
    }

    @Test
    public void syntaxErrorWithoutExpression() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(...)");
    }

    @Test
    public void syntaxErrorWithoutExpressionBeforeComma() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(..., 1)");
    }

    @Test
    public void syntaxErrorConditionalOperand() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "f(x ? ...[1] : 2)");
    }

    @Test
    public void syntaxErrorElementAccess() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "a[...[1]]");
    }

    @Test
    public void syntaxErrorPropertyValue() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "({ a: ...[1] })");
    }

    @Test
    public void syntaxErrorInitializer() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "var x = ...[1]");
    }

    @Test
    public void syntaxErrorIfCondition() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "if (...[1]) {}");
    }

    @Test
    public void syntaxErrorTemplate() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "`${...[1]}`");
    }

    @Test
    public void syntaxErrorNewWithoutExpression() {
        Utils.assertEvaluatorExceptionES6("syntax error (test#1)", "new C(...)");
    }

    @Test
    public void syntaxErrorYield() {
        Utils.assertEvaluatorExceptionES6(
                "syntax error (test#1)", "function* g() { yield ...[1]; }");
    }

    @Test
    public void syntaxErrorBeforeES6() {
        Utils.assertEvaluatorException_1_8("syntax error (test#1)", "Math.max(...[1, 2])");
    }

    @Test
    public void javaVarArgs() {
        String code = "java.lang.String.format('%s-%s', ...['a', 'b'])";
        Utils.assertWithAllModes_ES6("a-b", code + " + ''");
    }

    @Test
    public void javaConstructorAndOverloadedMethod() {
        String code = "new java.lang.StringBuilder(...['q']).append(...['x']).toString()";
        Utils.assertWithAllModes_ES6("qx", code + " + ''");
    }

    @Test
    public void toSource() {
        String code = "function f(){ return g(...a, 1) + new C(...b); } f.toString()";
        Utils.assertWithAllModes_ES6("function f(){ return g(...a, 1) + new C(...b); }", code);
    }

    @Test
    public void astToSource() {
        CompilerEnvirons env = new CompilerEnvirons();
        env.setLanguageVersion(Context.VERSION_ES6);
        AstRoot root = new Parser(env).parse("f(1, ...a, ...[2]);\nnew C(...b);\n", "test", 1);
        assertEquals("f(1, ...a, ...[2]);\nnew C(...b);\n", root.toSource());
    }

    @Test
    public void continuation() {
        String code = "function f() { new Continuation()(...[5]); return 1; } f()";
        Utils.runWithMode(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ES6);
                    TopLevel scope = cx.initStandardObjects();
                    Object result = cx.evaluateString(scope, code, "test", 1, null);
                    assertEquals(5, ((Number) result).intValue());
                    return null;
                },
                Context.EvaluationMethod.Interpreter);
    }
}
