; Copyright the Myna contributors.
; SPDX-License-Identifier: Apache-2.0 OR MIT
; Observe both copies before the MSVC callee can home any arguments.
.code
probe_duplicate PROC FRAME
    .endprolog
    movq rax, xmm0
    cmp rcx, rax
    sete al
    movzx eax, al
    ret
probe_duplicate ENDP
END
